package edu.birzeit.encs5150.lostfound.data;

/** The answer of a service method: did it work, and a message for the user. */
public class OperationResult {

    public final boolean ok;
    public final String message;
    public final long id;

    private OperationResult(boolean ok, String message, long id) {
        this.ok = ok;
        this.message = message;
        this.id = id;
    }

    public static OperationResult success(String message, long id) {
        return new OperationResult(true, message, id);
    }

    public static OperationResult error(String message) {
        return new OperationResult(false, message, -1);
    }
}
