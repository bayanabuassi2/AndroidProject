package edu.birzeit.encs5150.lostfound.model;

import java.io.Serializable;

/**
 * The search conditions of the Browse screen.
 * It is Serializable so it can travel inside a Bundle to a fragment.
 */
public class ReportFilter implements Serializable {

    public String keyword;          // searched in title and description
    public String type;             // LOST, FOUND or null
    public long categoryId;         // 0 = any
    public long locationId;         // 0 = any
    public String status;           // null = default for the screen
    public boolean newestFirst = true;
    public long ownerId;            // 0 = any owner
    public boolean publicOnly;      // only approved, resolved or closed reports

    public ReportFilter() {
    }

    public static ReportFilter fromSavedSearch(SavedSearch search) {
        ReportFilter filter = new ReportFilter();
        filter.keyword = search.getKeyword();
        filter.type = search.getReportType();
        filter.categoryId = search.getCategoryId();
        filter.locationId = search.getLocationId();
        filter.publicOnly = true;
        return filter;
    }
}
