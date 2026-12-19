package edu.birzeit.encs5150.lostfound.data.api;

import android.os.AsyncTask;

/**
 * One HTTP request on a background thread, the same structure as
 * ConnectionAsyncTask in Exp 8:
 *   onPreExecute()    UI thread  -> tell the screen we started (show progress)
 *   doInBackground()  new thread -> HttpManager does the request
 *   onPostExecute()   UI thread  -> give the result to the screen
 *
 * Usage: new ConnectionAsyncTask(listener).execute("GET", ApiConfig.CATEGORIES);
 *        new ConnectionAsyncTask(listener).execute("POST", url, jsonBody);
 */
public class ConnectionAsyncTask extends AsyncTask<String, String, HttpResult> {

    public interface Listener {
        void onStarted();

        void onFinished(HttpResult result);
    }

    private final Listener listener;

    public ConnectionAsyncTask(Listener listener) {
        this.listener = listener;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        if (listener != null) {
            listener.onStarted();
        }
    }

    @Override
    protected HttpResult doInBackground(String... params) {
        String method = params[0];
        String url = params[1];
        String body = params.length > 2 ? params[2] : null;
        return HttpManager.request(method, url, body);
    }

    @Override
    protected void onPostExecute(HttpResult result) {
        super.onPostExecute(result);
        if (listener != null) {
            listener.onFinished(result);
        }
    }
}
