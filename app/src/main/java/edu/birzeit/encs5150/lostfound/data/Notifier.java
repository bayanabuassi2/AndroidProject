package edu.birzeit.encs5150.lostfound.data;

import android.content.Context;

import edu.birzeit.encs5150.lostfound.data.db.NotificationDao;
import edu.birzeit.encs5150.lostfound.util.NotificationHelper;
import edu.birzeit.encs5150.lostfound.util.Session;

/**
 * Sends a notification to a user: always saved in the Notification table,
 * and also shown as an Android notification when that user is the one
 * logged in on this phone.
 */
public class Notifier {

    private Notifier() {
    }

    public static void notifyUser(Context context, long userId, String message, long relatedReportId) {
        new NotificationDao(context).add(userId, message, relatedReportId);
        if (userId == Session.getUserId(context)) {
            NotificationHelper.show(context, "Campus Lost & Found", message);
        }
    }
}
