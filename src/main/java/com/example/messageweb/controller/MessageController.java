package com.example.messageweb.controller;

import com.example.messageweb.model.Message;
import com.example.messageweb.service.MessageService;
import com.example.messageweb.service.ChatGptService; // ✅ Import du service ChatGPT
import com.example.messageweb.history.HistoricalMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private ChatGptService chatGptService; // ✅ Injecter le service ChatGPT

    // Pages HTML pour user1 et user2
    @GetMapping("/user1")
    public String user1() {
        return "user1"; // user1.html dans templates
    }

    @GetMapping("/user2")
    public String user2() {
        return "user2"; // user2.html dans templates
    }

    // REST API : récupérer les messages pour un utilisateur
    @GetMapping("/api/messages/{user}")
    @ResponseBody
    public List<Message> getMessages(@PathVariable String user) {
        return messageService.getMessagesForUser(user);
    }

    // REST API : envoyer un message
    @PostMapping("/api/messages/{sender}/to/{receiver}")
    @ResponseBody
    public void sendMessage(@PathVariable String sender, @PathVariable String receiver, @RequestBody String content) {
        messageService.addMessage(sender, receiver, content);

        // Si le receiver est le chatbot (user2), appeler ChatGPT pour répondre
        if ("user2".equals(receiver)) {
            String response = chatGptService.askChatGPT(content);
            // Ajouter la réponse du bot en message
            messageService.addMessage("user2", sender, response);
        }
    }

    // REST API : supprimer un message
    @DeleteMapping("/api/messages/{user}/{timestamp}")
    @ResponseBody
    public void deleteMessage(@PathVariable String user, @PathVariable long timestamp) {
        messageService.removeMessage(user, timestamp);
    }

    // API pour récupérer la conversation entre deux utilisateurs
    @GetMapping("/api/conversation/{userA}/{userB}")
    @ResponseBody
    public List<Message> getConversation(@PathVariable String userA, @PathVariable String userB) {
        return messageService.getConversation(userA, userB);
    }

    // API pour récupérer l'historique complet
    @GetMapping("/api/historical/conversation/{userA}/{userB}")
    @ResponseBody
    public List<HistoricalMessage> getHistoricalConversation(@PathVariable String userA, @PathVariable String userB) {
        return messageService.getConversationHistorical(userA, userB);
    }

    @GetMapping("/conversation/user1")
    public String conversationUser1Page() {
        return "conversation_user1";
    }

    @GetMapping("/conversation/user2")
    public String conversationUser2Page() {
        return "conversation_user2";
    }

    @GetMapping("/api/historical/conversationBetween")
    @ResponseBody
    public List<HistoricalMessage> getConversationBetween(
            @RequestParam String userA,
            @RequestParam String userB,
            @RequestParam long start,
            @RequestParam long end) {

        return messageService.getConversationBetweenDates(userA, userB, start, end);
    }

    // ✅ API pour récupérer une conversation entre deux utilisateurs dans un intervalle de dates
    @GetMapping("/api/historical/conversation/{userA}/{userB}/between")
    @ResponseBody
    public List<HistoricalMessage> getConversationBetweenDates(
            @PathVariable String userA,
            @PathVariable String userB,
            @RequestParam long start,
            @RequestParam long end) {

        return messageService.getConversationBetweenDates(userA, userB, start, end);
    }
}
