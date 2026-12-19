package edu.birzeit.encs5150.lostfound.ui.common;

import edu.birzeit.encs5150.lostfound.model.ReportFilter;

/**
 * Fragments talk to each other through their activity (Exp 7):
 * the list fragment calls openReport(...) and the activity shows the
 * details fragment.
 */
public interface ReportNavigator {

    void openReport(long reportId);

    void openBrowse(ReportFilter filter);

    void refreshIndicator();
}
