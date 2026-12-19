package edu.birzeit.encs5150.lostfound.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import edu.birzeit.encs5150.lostfound.R;
import edu.birzeit.encs5150.lostfound.ui.admin.AdminHomeActivity;
import edu.birzeit.encs5150.lostfound.ui.home.StudentHomeActivity;

/**
 * Android notifications, built like in Exp 3:
 * 1) create a notification channel, 2) build with NotificationCompat.Builder,
 * 3) check the permission at runtime, 4) send it with an id.
 * If the permission is refused, the in-app Notifications screen still works.
 */
public class NotificationHelper {

    private static final String MY_CHANNEL_ID = "lost_found_channel";
    private static final String MY_CHANNEL_NAME = "Lost & Found updates";
    private static int notificationId = 100;

    private NotificationHelper() {
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(MY_CHANNEL_ID, MY_CHANNEL_NAME, importance);
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static boolean hasPermission(Context context) {
        return Build.VERSION.SDK_INT < 33
                || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void show(Context context, String title, String body) {
        if (!hasPermission(context)) {
            return;   // the message is still saved in the in-app Notifications screen
        }
        createNotificationChannel(context);
        Class<?> target = Session.isAdmin(context) ? AdminHomeActivity.class : StudentHomeActivity.class;
        Intent intent = new Intent(context, target);
        intent.putExtra(StudentHomeActivity.EXTRA_OPEN_TAB, StudentHomeActivity.TAB_ALERTS);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, MY_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);
        try {
            NotificationManagerCompat.from(context).notify(notificationId++, builder.build());
        } catch (SecurityException e) {
            // permission removed while the app was running: ignore
        }
    }
}
