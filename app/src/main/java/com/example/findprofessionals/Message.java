package com.example.findprofessionals;


public class Message {

    private String senderUid;
    private String message;

    private long timestamp;

    public Message() {
        // Required empty constructor for Firebase
    }

    public Message(String senderUid, String message, long timestamp) {
        this.senderUid = senderUid;
        this.message = message;
        this.timestamp = timestamp;
    }


    public String getSenderUid() {
        return senderUid;
    }

    public void setSenderUid(String senderUid) {
        this.senderUid = senderUid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

}

