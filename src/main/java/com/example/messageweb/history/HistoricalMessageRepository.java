package com.example.messageweb.history;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HistoricalMessageRepository extends JpaRepository<HistoricalMessage, Long> {

    @Query("SELECT m FROM HistoricalMessage m " +
            "WHERE (m.sender = :userA AND m.receiver = :userB) OR (m.sender = :userB AND m.receiver = :userA) " +
            "ORDER BY m.timestamp ASC")
    List<HistoricalMessage> findConversationBetweenUsers(
            @Param("userA") String userA,
            @Param("userB") String userB
    );

    // Pour afficher les messages envoyés ou reçus par un seul utilisateur
    List<HistoricalMessage> findBySenderOrReceiverOrderByTimestampAsc(String sender, String receiver);

    // ✅ Récupérer la conversation entre 2 utilisateurs dans un intervalle de temps
    @Query("SELECT m FROM HistoricalMessage m " +
            "WHERE ((m.sender = :userA AND m.receiver = :userB) " +
            "   OR (m.sender = :userB AND m.receiver = :userA)) " +
            "  AND m.timestamp BETWEEN :start AND :end " +
            "ORDER BY m.timestamp ASC")
    List<HistoricalMessage> findConversationBetweenUsersAndTimestampBetween(
            @Param("userA") String userA,
            @Param("userB") String userB,
            @Param("start") long start,
            @Param("end") long end
    );
}
