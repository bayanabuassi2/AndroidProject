package edu.birzeit.encs5150.lostfound.data.api;

/** The answer of one HTTP request. code = -1 means the server could not be reached. */
public class HttpResult {

    public final int code;
    public final String body;
    public final String error;

    public HttpResult(int code, String body, String error) {
        this.code = code;
        this.body = body;
        this.error = error;
    }

    public boolean isSuccess() {
        return code >= 200 && code < 300;
    }

    public boolean isNetworkError() {
        return code == -1;
    }

    /** A short message for the user. */
    public String describe() {
        if (isNetworkError()) {
            return "Server unreachable (" + error + ")";
        }
        if (isSuccess()) {
            return "HTTP " + code;
        }
        String serverMessage = JsonParser.getErrorMessage(body);
        return "HTTP " + code + (serverMessage == null ? "" : ": " + serverMessage);
    }
}
