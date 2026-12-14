package com.peerbridge.app.model;

import java.util.Locale;

public class Peer {
    public final String name;
    public final String mainSubject;
    public final String yearDept;
    public final float rating;
    public final int reviews;
    public final int color;
    public final String[] subjects;
    public final String about;
    public final String[] availability;

    public Peer(String name, String mainSubject, String yearDept, float rating, int reviews, int color,
                String[] subjects, String about, String[] availability) {
        this.name = name;
        this.mainSubject = mainSubject;
        this.yearDept = yearDept;
        this.rating = rating;
        this.reviews = reviews;
        this.color = color;
        this.subjects = subjects;
        this.about = about;
        this.availability = availability;
    }

    public String initial() {
        return name.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    /** @param lowerQuery a lower-cased search term */
    public boolean teaches(String lowerQuery) {
        for (String s : subjects) {
            if (s.toLowerCase(Locale.ROOT).contains(lowerQuery)) return true;
        }
        return mainSubject.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }
}
