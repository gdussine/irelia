package irelia.core;

import irelia.service.RiotService;

public class IreliaException extends RuntimeException{

    private static final String FAILED_START = "Irelia failed to start";
    private static final String KEY_NOT_FOUND = "Riot API Key not found";
    private static final String KEY_ILLEGAL = "Illegal Riot API Key";
    private static final String FAILED_STOP = "%s failed to stop";
    private static final String FAILED_SERVICE_START = "%s failed to start";
    private static final String ALREADY_STOPPED = "Irelia is stopped and cannot be restarted: build a new instance";
    private static final String REQUEST_FAILED = "Fail to contact endpoint %s";
    private static final String STOPPED = "Irelia stopped before the request %s completed";
    private static final String UNREADABLE = "Unreadable response of %s, expected %s";

    public IreliaException(String message){
        super(message);
    }

    public IreliaException(String message, Throwable cause){
        super(message, cause);
    }

    public static IreliaException failedStart(Throwable cause){
        return new IreliaException(FAILED_START, cause);
    }

    public static IreliaException keyNotFound(Throwable cause){
        return new IreliaException(KEY_NOT_FOUND, cause);
    }

      public static IreliaException alreadyStopped(){
        return new IreliaException(ALREADY_STOPPED);
    }

      public static IreliaException keyIllegal(){
        return new IreliaException(KEY_ILLEGAL);
    }

    public static IreliaException riotServiceFailedStart(RiotService service, Throwable cause){
        return new IreliaException(FAILED_SERVICE_START.formatted(service.getName()), cause);
    }

    public static IreliaException riotServiceFailedStop(RiotService service, Throwable cause){
        return new IreliaException(FAILED_STOP.formatted(service.getName()), cause);
    }

    public static IreliaException requestFailed(Object request, Throwable cause){
        return new IreliaException(REQUEST_FAILED.formatted(request), cause);
    }

    public static IreliaException stopped(Object request){
        return new IreliaException(STOPPED.formatted(request));
    }

    /** The response body cannot be mapped to the expected type (malformed JSON, incompatible type...). */
    public static IreliaException unreadableResponse(Object request, Object expectedType, Throwable cause){
        return new IreliaException(UNREADABLE.formatted(request, expectedType), cause);
    }

    


}
