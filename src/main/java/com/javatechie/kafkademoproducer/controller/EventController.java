package com.javatechie.kafkademoproducer.controller;

import com.javatechie.kafkademoproducer.model.Event;
import com.javatechie.kafkademoproducer.service.EventProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/event")
public class EventController {

    @Autowired
    private EventProducerService eventProducerService;

    @PostMapping("/publish")
    public ResponseEntity<String> publishEvent(@RequestBody Event event) {
        String message = event.getMessage();
        for (int i = 1; i <= 10000; i++) {
            event.setId((long) i);
            event.setMessage(message + "_" + i);
            eventProducerService.publishEvent(event);
        }
        return ResponseEntity.ok("Event published successfully");
    }
}
