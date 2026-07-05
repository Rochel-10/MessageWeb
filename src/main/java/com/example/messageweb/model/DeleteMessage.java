package com.example.messageweb.model;

public class DeleteMessage {

    private String type;     // ex: "delete"
    private String user;     // utilisateur qui supprime le message
    private long timestamp;  // timestamp du message à supprimer

    // Constructeur vide requis pour Jackson
    public DeleteMessage() {}

    // Constructeur complet
    public DeleteMessage(String type, String user, long timestamp) {
        this.type = type;
        this.user = user;
        this.timestamp = timestamp;
    }

    // Getters et setters

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
