package edu.birzeit.encs5150.lostfound.data.api;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * HTTP requests with java.net.HttpURLConnection, like HttpManager in Exp 8.
 * getData does a GET; request also does POST, PUT and DELETE with a JSON body.
 * These methods block, so they must only run on a background thread
 * (inside doInBackground of an AsyncTask).
 */
public class HttpManager {

    private static final int TIMEOUT_MS = 5000;

    private HttpManager() {
    }

    /** GET as in Exp 8: returns the body, or null on any error. */
    public static String getData(String URL) {
        HttpResult result = request("GET", URL, null);
        return result.isSuccess() ? result.body : null;
    }

    public static HttpResult request(String method, String urlText, String jsonBody) {
        HttpURLConnection httpURLConnection = null;
        try {
            URL url = new URL(urlText);
            httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestMethod(method);
            httpURLConnection.setConnectTimeout(TIMEOUT_MS);
            httpURLConnection.setReadTimeout(TIMEOUT_MS);
            httpURLConnection.setRequestProperty("Accept", "application/json");
            if (jsonBody != null) {
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                OutputStream out = httpURLConnection.getOutputStream();
                out.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                out.close();
            }
            int code = httpURLConnection.getResponseCode();
            InputStream in = code < 400 ? httpURLConnection.getInputStream() : httpURLConnection.getErrorStream();
            StringBuilder stringBuilder = new StringBuilder();
            if (in != null) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String line = bufferedReader.readLine();
                while (line != null) {
                    stringBuilder.append(line).append('\n');
                    line = bufferedReader.readLine();
                }
                bufferedReader.close();
            }
            return new HttpResult(code, stringBuilder.toString(), null);
        } catch (Exception ex) {
            Log.d("HttpURLConnection", ex.toString());
            return new HttpResult(-1, null, ex.getClass().getSimpleName());
        } finally {
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
            }
        }
    }
}
