package edu.birzeit.encs5150.lostfound.data.sync;

import android.content.Context;
import android.os.AsyncTask;

import edu.birzeit.encs5150.lostfound.util.NetworkUtil;

/**
 * Runs SyncManager on a background thread (AsyncTask from Exp 8).
 *   Params   = Void   (nothing to pass)
 *   Progress = String (messages such as "Uploading 2 of 5...")
 *   Result   = SyncManager.SyncResult
 */
public class SyncAsyncTask extends AsyncTask<Void, String, SyncManager.SyncResult> {

    public interface Listener {
        void onSyncProgress(String message);

        void onSyncFinished(SyncManager.SyncResult result);
    }

    private static boolean running = false;

    private final Context context;
    private final Listener listener;

    public SyncAsyncTask(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
    }

    public static boolean isRunning() {
        return running;
    }

    /** Starts a sync if there is a network and no other sync is running. Returns true if it started. */
    public static boolean startIfPossible(Context context, Listener listener) {
        if (running || !NetworkUtil.canReachServer(context)) {
            return false;
        }
        new SyncAsyncTask(context, listener).execute();
        return true;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        running = true;
        if (listener != null) {
            listener.onSyncProgress("Connecting to the server...");
        }
    }

    @Override
    protected SyncManager.SyncResult doInBackground(Void... voids) {
        return new SyncManager(context).sync(this::publishProgress);
    }

    @Override
    protected void onProgressUpdate(String... values) {
        super.onProgressUpdate(values);
        if (listener != null && values.length > 0) {
            listener.onSyncProgress(values[0]);
        }
    }

    @Override
    protected void onPostExecute(SyncManager.SyncResult result) {
        super.onPostExecute(result);
        running = false;
        if (listener != null) {
            listener.onSyncFinished(result);
        }
    }
}
