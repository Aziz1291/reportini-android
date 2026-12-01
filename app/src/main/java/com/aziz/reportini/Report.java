package com.aziz.reportini;

public class Report {

    public String title;
    public String category;
    public String description;
    public double latitude;
    public double longitude;
    public String status;

    public Report() {
    }

    public Report(String title, String category, String description, double latitude, double longitude, String status) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
    }
}
