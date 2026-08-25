package com.wexa.logistics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@SpringBootApplication
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LogisticsApplication {

    private final LogisticsService logisticsService;

    public LogisticsApplication(LogisticsService logisticsService) {
        this.logisticsService = logisticsService;
    }

    public static void main(String[] args) {
        SpringApplication.run(LogisticsApplication.class, args);
    }

    @GetMapping("/trace")
    public ResponseEntity<List<Map<String, Object>>> trace(@RequestParam(defaultValue = "506167") String pincode) {
        return ResponseEntity.ok(logisticsService.tracePincode(pincode));
    }

    @GetMapping("/fastest-route")
    public ResponseEntity<Map<String, Object>> route(
            @RequestParam(defaultValue = "FAC-01") String factoryId, 
            @RequestParam(defaultValue = "HUB-01") String hubId) {
        return ResponseEntity.ok(logisticsService.findFastestRoute(factoryId, hubId));
    }
}