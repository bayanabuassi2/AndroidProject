package edu.birzeit.encs5150.lostfound.data.api;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import edu.birzeit.encs5150.lostfound.model.CampusLocation;
import edu.birzeit.encs5150.lostfound.model.Category;
import edu.birzeit.encs5150.lostfound.model.Claim;
import edu.birzeit.encs5150.lostfound.model.Report;

/**
 * Converts between JSON text and our Java objects, like StudentJsonParser in Exp 8.
 * Parsing methods return null when the JSON is not valid, so a bad server
 * answer never crashes the app.
 */
public class JsonParser {

    private JsonParser() {
    }

    // ---------------- JSON -> objects ----------------

    /** [{"id":1,"name":"Electronics","active":true}, ...] */
    public static List<Category> getCategoriesFromJson(String json) {
        List<Category> categories;
        try {
            JSONArray jsonArray = new JSONArray(json);
            categories = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Category category = new Category();
                category.setServerId(jsonObject.getLong("id"));
                category.setName(jsonObject.getString("name"));
                category.setActive(jsonObject.optBoolean("active", true));
                categories.add(category);
            }
        } catch (JSONException | NullPointerException e) {
            e.printStackTrace();
            return null;
        }
        return categories;
    }

    /** [{"id":1,"name":"Main Library","areaDescription":"...","active":true}, ...] */
    public static List<CampusLocation> getLocationsFromJson(String json) {
        List<CampusLocation> locations;
        try {
            JSONArray jsonArray = new JSONArray(json);
            locations = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                CampusLocation location = new CampusLocation();
                location.setServerId(jsonObject.getLong("id"));
                location.setName(jsonObject.getString("name"));
                location.setAreaDescription(jsonObject.optString("areaDescription", ""));
                location.setActive(jsonObject.optBoolean("active", true));
                locations.add(location);
            }
        } catch (JSONException | NullPointerException e) {
            e.printStackTrace();
            return null;
        }
        return locations;
    }

    /** The "id" the server gave a saved object, or -1. */
    public static long getId(String json) {
        try {
            return new JSONObject(json).getLong("id");
        } catch (JSONException | NullPointerException e) {
            return -1;
        }
    }

    /** {"error":"..."} from ApiExceptionHandler, or null. */
    public static String getErrorMessage(String json) {
        try {
            return new JSONObject(json).optString("error", null);
        } catch (JSONException | NullPointerException e) {
            return null;
        }
    }

    // ---------------- objects -> JSON ----------------

    public static String reportToJson(Report r) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("clientRef", r.getClientRef());
        o.put("ownerEmail", r.getOwnerEmail());
        o.put("ownerName", r.getOwnerFirstName() + " " + r.getOwnerLastName());
        o.put("type", r.getType());
        o.put("title", r.getTitle());
        o.put("categoryName", r.getCategoryName());
        o.put("locationName", r.getLocationName());
        o.put("description", r.getDescription());
        o.put("itemDate", r.getItemDate());
        o.put("itemTime", r.getItemTime() == null ? JSONObject.NULL : r.getItemTime());
        o.put("contactPreference", r.getContactPreference());
        o.put("status", r.getStatus());
        o.put("hasPhoto", r.getImagePath() != null);
        o.put("createdAt", r.getCreatedAt());
        o.put("updatedAt", r.getUpdatedAt());
        return o.toString();
    }

    public static String claimToJson(Claim c, String reportClientRef) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("clientRef", c.getClientRef());
        o.put("reportClientRef", reportClientRef);
        o.put("claimantEmail", c.getClaimantEmail());
        o.put("claimantName", c.getClaimantName());
        o.put("explanation", c.getExplanation());
        o.put("privateDetail", c.getPrivateDetail());
        o.put("status", c.getStatus());
        o.put("submittedAt", c.getSubmittedAt());
        o.put("decisionNote", c.getDecisionNote() == null ? JSONObject.NULL : c.getDecisionNote());
        o.put("updatedAt", c.getUpdatedAt());
        return o.toString();
    }

    public static String categoryToJson(Category c) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", c.getName());
        o.put("active", c.isActive());
        return o.toString();
    }

    public static String locationToJson(CampusLocation l) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", l.getName());
        o.put("areaDescription", l.getAreaDescription() == null ? "" : l.getAreaDescription());
        o.put("active", l.isActive());
        return o.toString();
    }
}
