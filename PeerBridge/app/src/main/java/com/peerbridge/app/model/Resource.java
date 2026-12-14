package com.peerbridge.app.model;

public class Resource {
    public static final String TYPE_NOTES = "Notes";
    public static final String TYPE_BOOK = "Book";
    public static final String TYPE_VIDEO = "Video";
    public static final String TYPE_LAB = "Lab Manual";
    public static final String TYPE_PAPER = "Question Paper";

    public static final String[] TYPES = {TYPE_NOTES, TYPE_BOOK, TYPE_VIDEO, TYPE_LAB, TYPE_PAPER};

    public long id;
    public String title;
    public String subject;
    public String type;
    public String sharedBy;
    public String description;
    public String link;
    public int likes;
    public boolean requested;
    public long createdAt;
}
