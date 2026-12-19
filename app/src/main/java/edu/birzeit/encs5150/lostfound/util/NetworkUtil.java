package edu.birzeit.encs5150.lostfound.util;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

/** Is there a network? Does Android 17 still need the "Nearby devices" permission? */
public class NetworkUtil {

    /** Android 17 (API 37) blocks connections to the laptop (10.0.2.2) without this permission. */
    public static final String LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";

    private NetworkUtil() {
    }

    public static boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            return false;
        }
        Network network = cm.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    public static boolean needsLocalNetworkPermission(Context context) {
        return Build.VERSION.SDK_INT >= 37
                && context.checkSelfPermission(LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED;
    }

    /** True when a request to the server can be tried right now. */
    public static boolean canReachServer(Context context) {
        return isOnline(context) && !needsLocalNetworkPermission(context);
    }
}
