package com.example.messageweb.history;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoricalMessageController {

    @Autowired
    private HistoricalMessageService historicalMessageService;

    @GetMapping("/{username}")
    public List<HistoricalMessage> getUserHistory(@PathVariable String username) {
        return historicalMessageService.getUserHistory(username);
    }
}
