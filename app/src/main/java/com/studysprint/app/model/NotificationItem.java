package com.studysprint.app.model;

/**
 * Represents a student reminder notification shown from the Home bell dialog.
 */
public class NotificationItem {
    private final String title;
    private final String subtitle;
    private final String timeAgo;

    public NotificationItem(String title, String subtitle, String timeAgo) {
        this.title = title;
        this.subtitle = subtitle;
        this.timeAgo = timeAgo;
    }

    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getTimeAgo() { return timeAgo; }
}
