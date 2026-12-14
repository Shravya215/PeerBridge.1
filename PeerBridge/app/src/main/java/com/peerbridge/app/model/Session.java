package com.peerbridge.app.model;

public class Session {
    public static final String STATUS_UPCOMING = "UPCOMING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public long id;
    public String topic;
    public String peer;
    /** dd/MM/yyyy */
    public String date;
    /** Morning, Afternoon, Evening or Night */
    public String timeOfDay;
    public String message;
    public long triggerAt;
    public String status;
}
