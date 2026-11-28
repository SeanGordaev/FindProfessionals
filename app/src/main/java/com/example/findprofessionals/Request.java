package com.example.findprofessionals;

public class Request {
    private String RID;

    private String UID;

    private String title;
    private String category;
    private String description;

    private String dateRequest;
    private String hourRequest;
    private boolean isRelevant;
    public Request(String RID, String UID, String title, String category, String description, String dateRequest, String hourRequest, boolean isRelevant) {
        this.RID = RID;
        this.UID = UID;
        this.title = title;
        this.category = category;
        this.description = description;
        this.dateRequest = dateRequest;
        this.hourRequest = hourRequest;
        this.isRelevant = isRelevant;

    }

    public Request() {

    }

    public String getUID() {
        return UID;
    }

    public void setUID(String UID) {
        this.UID = UID;
    }

    public String getRID() {
        return RID;
    }

    public void setRID(String RID) {
        this.RID = RID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDateRequest() {
        return dateRequest;
    }

    public void setDateRequest(String dateRequest) {
        this.dateRequest = dateRequest;
    }

    public String getHourRequest() {
        return hourRequest;
    }

    public void setHourRequest(String hourRequest) {
        this.hourRequest = hourRequest;
    }

    public boolean isRelevant() {
        return isRelevant;
    }

    public void setRelevant(boolean relevant) {
        isRelevant = relevant;
    }

}
