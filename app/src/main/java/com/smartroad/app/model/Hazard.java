package com.smartroad.app.model;

/** Data model for a road hazard report stored in Firestore ("hazards" collection). */
public class Hazard {
    private String id;
    private String type;          // Pothole, Flooding, Fallen Tree, Traffic Accident, Damaged Road Sign, Broken Traffic Light
    private String description;
    private String status;        // New, Under Investigation, Resolved
    private double latitude;
    private double longitude;
    private String photoBase64;   // compressed JPEG as Base64
    private String userId;
    private String username;
    private String realName;
    private String userAgent;
    private long timestamp;       // epoch millis (report date & time)

    public Hazard() {}            // required by Firestore

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getPhotoBase64() { return photoBase64; }
    public void setPhotoBase64(String photoBase64) { this.photoBase64 = photoBase64; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
