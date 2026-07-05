package com.example.messageweb.model;

public class Message {
    private String sender;
    private String receiver;
    private String content;
    private long timestamp;

    // 🔥 Constructeur par défaut
    public Message() {
        this.timestamp = System.currentTimeMillis(); // Définit le timestamp automatiquement
    }

    // 🔥 Constructeur avec paramètres
    public Message(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.timestamp = System.currentTimeMillis(); // Définit le timestamp à la création
    }

    // ✅ Getter et Setter pour sender
    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    // ✅ Getter et Setter pour receiver
    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    // ✅ Getter et Setter pour content
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    // ✅ Getter et Setter pour timestamp
    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
