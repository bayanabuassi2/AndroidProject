package edu.birzeit.encs5150.lostfound.data;

import android.content.Context;

import edu.birzeit.encs5150.lostfound.data.db.LookupDao;
import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.data.db.SyncQueueDao;
import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.SyncItem;
import edu.birzeit.encs5150.lostfound.model.User;

/** Administrator changes to categories and campus locations. */
public class LookupService {

    private LookupService() {
    }

    public static OperationResult addCategory(Context context, User admin, String name) {
        if (name == null || name.trim().length() < 2) {
            return OperationResult.error("Enter a category name (at least 2 letters).");
        }
        long id = new LookupDao(context).insertCategory(name);
        if (id == -1) {
            return OperationResult.error("A category with this name already exists.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_CATEGORY, id, SyncItem.OP_CREATE);
        new NotificationDao(context).log(admin.getId(), "ADMIN_CATEGORY_ADDED", id, name.trim());
        return OperationResult.success("Category added.", id);
    }

    public static OperationResult updateCategory(Context context, User admin, Category c, String name, boolean active) {
        if (name == null || name.trim().length() < 2) {
            return OperationResult.error("Enter a category name (at least 2 letters).");
        }
        if (!new LookupDao(context).updateCategory(c.getId(), name, active)) {
            return OperationResult.error("Another category already has this name.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_CATEGORY, c.getId(),
                c.getServerId() > 0 ? SyncItem.OP_UPDATE : SyncItem.OP_CREATE);
        new NotificationDao(context).log(admin.getId(), "ADMIN_CATEGORY_UPDATED", c.getId(),
                name.trim() + (active ? " (active)" : " (inactive)"));
        return OperationResult.success("Category saved.", c.getId());
    }

    public static OperationResult addLocation(Context context, User admin, String name, String description) {
        if (name == null || name.trim().length() < 2) {
            return OperationResult.error("Enter a location name (at least 2 letters).");
        }
        long id = new LookupDao(context).insertLocation(name, description);
        if (id == -1) {
            return OperationResult.error("A location with this name already exists.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_LOCATION, id, SyncItem.OP_CREATE);
        new NotificationDao(context).log(admin.getId(), "ADMIN_LOCATION_ADDED", id, name.trim());
        return OperationResult.success("Location added.", id);
    }

    public static OperationResult updateLocation(Context context, User admin, CampusLocation l,
                                                 String name, String description, boolean active) {
        if (name == null || name.trim().length() < 2) {
            return OperationResult.error("Enter a location name (at least 2 letters).");
        }
        if (!new LookupDao(context).updateLocation(l.getId(), name, description, active)) {
            return OperationResult.error("Another location already has this name.");
        }
        new SyncQueueDao(context).enqueue(SyncItem.TYPE_LOCATION, l.getId(),
                l.getServerId() > 0 ? SyncItem.OP_UPDATE : SyncItem.OP_CREATE);
        new NotificationDao(context).log(admin.getId(), "ADMIN_LOCATION_UPDATED", l.getId(),
                name.trim() + (active ? " (active)" : " (inactive)"));
        return OperationResult.success("Location saved.", l.getId());
    }
}
