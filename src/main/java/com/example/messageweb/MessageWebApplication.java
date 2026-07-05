package com.example.messageweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling //tâches programmées (comme auto-effacement)
public class MessageWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageWebApplication.class, args);
        System.out.println("🚀 Application démarrée avec WebSocket !");
    }

}

