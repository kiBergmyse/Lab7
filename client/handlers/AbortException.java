package client.handlers;

public class AbortException extends RuntimeException { 
    public AbortException(String message) {
        super(message);
    }
}