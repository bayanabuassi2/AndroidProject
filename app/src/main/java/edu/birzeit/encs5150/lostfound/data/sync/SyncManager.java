package edu.birzeit.encs5150.lostfound.data.sync;

import android.content.Context;

import java.util.List;

import edu.birzeit.encs5150.lostfound.data.api.ApiConfig;
import edu.birzeit.encs5150.lostfound.data.api.HttpManager;
import edu.birzeit.encs5150.lostfound.data.api.HttpResult;
import edu.birzeit.encs5150.lostfound.data.api.JsonParser;
import edu.birzeit.encs5150.lostfound.data.db.ClaimDao;
import edu.birzeit.encs5150.lostfound.data.db.LookupDao;
import edu.birzeit.encs5150.lostfound.data.db.ReportDao;
import edu.birzeit.encs5150.lostfound.data.db.SyncQueueDao;
import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.Claim;
import edu.birzeit.encs5150.lostfound.model.Report;
import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.util.DateUtils;
import edu.birzeit.encs5150.lostfound.util.SharedPrefManager;

/**
 * Offline mode: every change is saved in SQLite first and added to the
 * SyncQueue. sync() uploads the queue in order (oldest first) and then
 * downloads categories and locations.
 *
 *  - network error or server down (5xx): stop, everything stays "Pending Sync"
 *  - 2xx: save the server id, mark the record "Synced"
 *  - 4xx: mark the item "Sync failed" with the server's message and continue
 *
 * It runs on a background thread (SyncAsyncTask.doInBackground).
 */
public class SyncManager {

    public interface ProgressListener {
        void onProgress(String message);
    }

    /** Summary shown to the user after a sync. */
    public static class SyncResult {
        public int uploaded;
        public int failed;
        public int categories = -1;
        public int locations = -1;
        public boolean reachedServer;
        public String message;
        public int pendingLeft;

        public String summary() {
            StringBuilder sb = new StringBuilder();
            if (!reachedServer) {
                sb.append("Could not reach the server. ").append(message == null ? "" : message);
            } else {
                sb.append("Uploaded ").append(uploaded).append(" change").append(uploaded == 1 ? "" : "s");
                if (failed > 0) {
                    sb.append(", ").append(failed).append(" failed");
                }
                if (categories >= 0) {
                    sb.append(". Downloaded ").append(categories).append(" categories and ")
                            .append(locations).append(" locations");
                }
                sb.append('.');
            }
            if (pendingLeft > 0) {
                sb.append(" Still pending: ").append(pendingLeft).append('.');
            }
            return sb.toString();
        }
    }

    private final Context context;
    private final SyncQueueDao queueDao;
    private final ReportDao reportDao;
    private final ClaimDao claimDao;
    private final LookupDao lookupDao;

    public SyncManager(Context context) {
        this.context = context.getApplicationContext();
        queueDao = new SyncQueueDao(this.context);
        reportDao = new ReportDao(this.context);
        claimDao = new ClaimDao(this.context);
        lookupDao = new LookupDao(this.context);
    }

    public SyncResult sync(ProgressListener progress) {
        SyncResult result = new SyncResult();
        result.reachedServer = true;
        List<SyncItem> items = queueDao.getPending();
        int index = 0;
        for (SyncItem item : items) {
            index++;
            if (progress != null) {
                progress.onProgress("Uploading " + index + " of " + items.size() + "...");
            }
            HttpResult res;
            try {
                res = upload(item);
            } catch (Exception e) {
                queueDao.markFailed(item.getId(), e.getClass().getSimpleName());
                markRecord(item, -1, SyncItem.FAILED);
                result.failed++;
                continue;
            }
            if (res == null) {
                // the record was not found locally, nothing to send
                queueDao.markSynced(item.getId());
                continue;
            }
            if (res.isNetworkError() || res.code >= 500) {
                result.reachedServer = !res.isNetworkError();
                result.message = res.describe();
                break;   // keep the rest pending, try again later
            }
            if (res.isSuccess()) {
                long serverId = JsonParser.getId(res.body);
                markRecord(item, serverId, SyncItem.SYNCED);
                queueDao.markSynced(item.getId());
                result.uploaded++;
            } else {
                if (res.code == 404 && SyncItem.OP_UPDATE.equals(item.getOperation())) {
                    // the server lost the record: send it again as new next time
                    queueDao.changeToCreate(item.getId());
                    markRecord(item, -1, SyncItem.FAILED);
                }
                queueDao.markFailed(item.getId(), res.describe());
                markRecord(item, -1, SyncItem.FAILED);
                result.failed++;
            }
        }

        if (result.reachedServer && result.message == null) {
            if (progress != null) {
                progress.onProgress("Downloading categories and locations...");
            }
            pullLookups(result);
        }
        if (result.reachedServer && result.message == null) {
            SharedPrefManager.getInstance(context).writeString(SharedPrefManager.KEY_LAST_SYNC, DateUtils.now());
        }
        SharedPrefManager.getInstance(context).writeBoolean(SharedPrefManager.KEY_SERVER_REACHABLE,
                result.reachedServer && result.message == null);
        result.pendingLeft = queueDao.countPending();
        return result;
    }

    /** GET /api/categories and GET /api/locations, saved into SQLite. */
    public void pullLookups(SyncResult result) {
        String categoriesJson = HttpManager.getData(ApiConfig.CATEGORIES);
        List<Category> categories = categoriesJson == null ? null : JsonParser.getCategoriesFromJson(categoriesJson);
        if (categories != null) {
            for (Category c : categories) {
                lookupDao.upsertCategoryFromServer(c.getServerId(), c.getName(), c.isActive());
            }
            result.categories = categories.size();
        }
        String locationsJson = HttpManager.getData(ApiConfig.LOCATIONS);
        List<CampusLocation> locations = locationsJson == null ? null : JsonParser.getLocationsFromJson(locationsJson);
        if (locations != null) {
            for (CampusLocation l : locations) {
                lookupDao.upsertLocationFromServer(l.getServerId(), l.getName(), l.getAreaDescription(), l.isActive());
            }
            result.locations = locations.size();
        }
        if (categories == null || locations == null) {
            result.categories = Math.max(result.categories, 0);
            result.locations = Math.max(result.locations, 0);
        }
    }

    /** Builds the JSON from the newest values in SQLite and sends it. */
    private HttpResult upload(SyncItem item) throws Exception {
        switch (item.getRecordType()) {
            case SyncItem.TYPE_REPORT: {
                Report r = reportDao.getById(item.getRecordId());
                if (r == null) {
                    return null;
                }
                String json = JsonParser.reportToJson(r);
                if (r.getServerId() > 0) {
                    return HttpManager.request("PUT", ApiConfig.REPORTS + "/" + r.getServerId(), json);
                }
                return HttpManager.request("POST", ApiConfig.REPORTS, json);
            }
            case SyncItem.TYPE_CLAIM: {
                Claim c = claimDao.getById(item.getRecordId());
                if (c == null) {
                    return null;
                }
                Report r = reportDao.getById(c.getReportId());
                String json = JsonParser.claimToJson(c, r == null ? "" : r.getClientRef());
                if (c.getServerId() > 0) {
                    return HttpManager.request("PUT", ApiConfig.CLAIMS + "/" + c.getServerId(), json);
                }
                return HttpManager.request("POST", ApiConfig.CLAIMS, json);
            }
            case SyncItem.TYPE_CATEGORY: {
                Category c = lookupDao.getCategory(item.getRecordId());
                if (c == null) {
                    return null;
                }
                String json = JsonParser.categoryToJson(c);
                if (c.getServerId() > 0) {
                    return HttpManager.request("PUT", ApiConfig.CATEGORIES + "/" + c.getServerId(), json);
                }
                return HttpManager.request("POST", ApiConfig.CATEGORIES, json);
            }
            case SyncItem.TYPE_LOCATION: {
                CampusLocation l = lookupDao.getLocation(item.getRecordId());
                if (l == null) {
                    return null;
                }
                String json = JsonParser.locationToJson(l);
                if (l.getServerId() > 0) {
                    return HttpManager.request("PUT", ApiConfig.LOCATIONS + "/" + l.getServerId(), json);
                }
                return HttpManager.request("POST", ApiConfig.LOCATIONS, json);
            }
            default:
                return null;
        }
    }

    private void markRecord(SyncItem item, long serverId, String status) {
        switch (item.getRecordType()) {
            case SyncItem.TYPE_REPORT:
                reportDao.setSync(item.getRecordId(), serverId, status);
                break;
            case SyncItem.TYPE_CLAIM:
                claimDao.setSync(item.getRecordId(), serverId, status);
                break;
            case SyncItem.TYPE_CATEGORY:
                lookupDao.setCategorySync(item.getRecordId(), serverId, status);
                break;
            case SyncItem.TYPE_LOCATION:
                lookupDao.setLocationSync(item.getRecordId(), serverId, status);
                break;
            default:
                break;
        }
    }
}
