package com.example.messageweb.service;

import com.example.messageweb.model.Message;
import com.example.messageweb.model.DeleteMessage;
import com.example.messageweb.history.HistoricalMessageService;
import com.example.messageweb.history.HistoricalMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class MessageService {

    private final ConcurrentHashMap<String, List<Message>> messagesMap = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private OnMessageDeleted onMessageDeleted;

    @Autowired
    private HistoricalMessageService historicalMessageService;

    public MessageService() {
        messagesMap.put("user1", new ArrayList<>());
        messagesMap.put("user2", new ArrayList<>());
    }

    public List<Message> getMessagesForUser(String receiver) {
        return messagesMap.getOrDefault(receiver, new ArrayList<>());
    }

    public void addMessage(String sender, String receiver, String content) {
        Message msg = new Message(sender, receiver, content);
        msg.setTimestamp(System.currentTimeMillis());

        messagesMap.computeIfAbsent(receiver, k -> new ArrayList<>()).add(msg);
        messagesMap.computeIfAbsent(sender, k -> new ArrayList<>()).add(msg);

        scheduler.schedule(() -> removeMessage(receiver, msg.getTimestamp()), 30, TimeUnit.SECONDS);
        scheduler.schedule(() -> removeMessage(sender, msg.getTimestamp()), 30, TimeUnit.SECONDS);

        historicalMessageService.saveMessage(sender, receiver, content, msg.getTimestamp());
    }

    public void removeMessage(String receiver, long timestamp) {
        List<Message> list = messagesMap.get(receiver);
        if (list != null) {
            synchronized (list) {
                boolean removed = list.removeIf(m -> m.getTimestamp() == timestamp);
                if (removed && onMessageDeleted != null) {
                    DeleteMessage deleteMsg = new DeleteMessage("delete", receiver, timestamp);
                    onMessageDeleted.onDeleted(deleteMsg);
                }
            }
        }
    }

    public void setOnMessageDeleted(OnMessageDeleted callback) {
        this.onMessageDeleted = callback;
    }

    public interface OnMessageDeleted {
        void onDeleted(DeleteMessage deleteMessage);
    }

    public List<Message> getConversation(String userA, String userB) {
        List<Message> conversation = new ArrayList<>();
        conversation.addAll(messagesMap.getOrDefault(userA, new ArrayList<>()));
        conversation.addAll(messagesMap.getOrDefault(userB, new ArrayList<>()));
        conversation.sort((m1, m2) -> Long.compare(m1.getTimestamp(), m2.getTimestamp()));
        return conversation;
    }

    public List<HistoricalMessage> getConversationHistorical(String userA, String userB) {
        return historicalMessageService.getConversation(userA, userB);
    }

    // Récupérer la conversation historique entre deux dates (timestamps en long)
    public List<HistoricalMessage> getConversationBetweenDates(String userA, String userB, long startTimestamp, long endTimestamp) {
        return historicalMessageService.getConversationBetweenDates(userA, userB, startTimestamp, endTimestamp);
    }
}
