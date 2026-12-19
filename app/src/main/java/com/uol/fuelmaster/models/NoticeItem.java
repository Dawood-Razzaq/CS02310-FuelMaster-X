package com.uol.fuelmaster.models;

// Lab 1 & 2: OOP Model for NoticeItem data
public class NoticeItem {
    private String noticeId;
    private String title;
    private String message;
    private String authorName;
    private String authorRole;
    private String timeText;
    private long timestamp;

    public NoticeItem() {
        // Empty constructor for Firebase
    }

    public NoticeItem(String noticeId, String title, String message, String authorName, String authorRole, String timeText, long timestamp) {
        this.noticeId = noticeId;
        this.title = title;
        this.message = message;
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.timeText = timeText;
        this.timestamp = timestamp;
    }

    public String getNoticeId() { return noticeId; }
    public void setNoticeId(String noticeId) { this.noticeId = noticeId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }

    public String getTimeText() { return timeText; }
    public void setTimeText(String timeText) { this.timeText = timeText; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
