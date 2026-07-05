package com.example.messageweb.history;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class HistoricalMessageService {

    @Autowired
    private HistoricalMessageRepository repository;

    // Sauvegarder un message dans l'historique
    public void saveMessage(String sender, String receiver, String content, long timestamp) {
        HistoricalMessage hm = new HistoricalMessage(sender, receiver, content, timestamp);
        repository.save(hm);
    }

    // Récupérer tous les messages envoyés ou reçus par un utilisateur
    public List<HistoricalMessage> getUserHistory(String username) {
        return repository.findBySenderOrReceiverOrderByTimestampAsc(username, username);
    }

    // Récupérer la conversation entre 2 utilisateurs
    public List<HistoricalMessage> getConversation(String userA, String userB) {
        return repository.findConversationBetweenUsers(userA, userB);
    }

    // ✅ Récupérer la conversation entre 2 utilisateurs dans un intervalle de temps
    public List<HistoricalMessage> getConversationBetweenDates(String userA, String userB, long startTimestamp, long endTimestamp) {
        return repository.findConversationBetweenUsersAndTimestampBetween(
                userA, userB, startTimestamp, endTimestamp
        );
    }
}
