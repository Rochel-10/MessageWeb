package com.example.messageweb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class ChatGptService {

    @Value("${openai.api.key}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String askChatGPT(String question) {
        try {
            // Construire le corps JSON (modèle chat)
            String jsonBody = """
                {
                  "model": "gpt-3.5-turbo",
                  "messages": [
                    {"role": "user", "content": "%s"}
                  ]
                }
                """.formatted(question.replace("\"", "\\\""));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Extraire la réponse (parse JSON basique, ou utilise une lib JSON pour plus propre)
            String body = response.body();
            // Exemple simple: trouver la réponse dans le JSON (à adapter)
            int start = body.indexOf("\"content\":\"") + 11;
            int end = body.indexOf("\"", start);
            if (start > 10 && end > start) {
                return body.substring(start, end).replace("\\n", "\n");
            } else {
                return "Je n'ai pas compris la réponse du serveur.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de l'appel à ChatGPT : " + e.getMessage();
        }
    }
}
