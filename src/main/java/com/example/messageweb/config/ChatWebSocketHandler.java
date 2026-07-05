package com.example.messageweb.config;

import com.example.messageweb.model.DeleteMessage;
import com.example.messageweb.model.Message;
import com.example.messageweb.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final MessageService messageService;

    // Injection via constructeur
    public ChatWebSocketHandler(MessageService messageService) {
        this.messageService = messageService;

        // Configure le callback pour suppression automatique
        this.messageService.setOnMessageDeleted(deleteMsg -> {
            try {
                broadcastDeleteMessage(deleteMsg);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
        System.out.println("Connection established: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        String payload = message.getPayload();

        if (payload.contains("\"type\":\"delete\"")) {
            // C'est un message de suppression
            DeleteMessage deleteMsg = objectMapper.readValue(payload, DeleteMessage.class);
            messageService.removeMessage(deleteMsg.getUser(), deleteMsg.getTimestamp());

            // Notifier tous les clients pour mettre à jour l'interface
            broadcastDeleteMessage(deleteMsg);

        } else {
            // C'est un message classique
            Message msg = objectMapper.readValue(payload, Message.class);
            messageService.addMessage(msg.getSender(), msg.getReceiver(), msg.getContent());

            String msgJson = objectMapper.writeValueAsString(msg);
            broadcastMessage(msgJson);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session.getId());
        System.out.println("Connection closed: " + session.getId());
    }

    // Méthode pour envoyer un message JSON à tous les clients connectés
    private void broadcastMessage(String messageJson) throws IOException {
        for (WebSocketSession ws : sessions.values()) {
            if (ws.isOpen()) {
                ws.sendMessage(new TextMessage(messageJson));
            }
        }
    }

    // Méthode pour notifier tous les clients d’une suppression
    private void broadcastDeleteMessage(DeleteMessage deleteMsg) throws IOException {
        String deleteMsgJson = objectMapper.writeValueAsString(deleteMsg);
        broadcastMessage(deleteMsgJson);
    }

}
