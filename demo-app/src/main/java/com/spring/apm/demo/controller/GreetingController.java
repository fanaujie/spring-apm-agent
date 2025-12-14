package com.spring.apm.demo.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/greeting")
public class GreetingController {

    @GetMapping("/hello")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of(
                "message", "Hello, World!",
                "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(Map.of(
                "keyword", keyword,
                "results", new String[]{"result1", "result2", "result3"},
                "count", 3
        ));
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submit(@RequestBody SubmitRequest request) {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", request.getMessage(),
                "id", System.currentTimeMillis()
        ));
    }

    @GetMapping("/error")
    public ResponseEntity<Map<String, String>> error() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Something went wrong!"));
    }

    @GetMapping("/slow")
    public ResponseEntity<Map<String, String>> slow() throws InterruptedException {
        Thread.sleep(2000);
        return ResponseEntity.ok(Map.of(
                "message", "This was a slow response",
                "delay", "2000ms"
        ));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitRequest {
        private String message;
    }
}
