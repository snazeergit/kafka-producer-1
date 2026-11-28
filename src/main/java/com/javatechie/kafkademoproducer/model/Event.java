package com.javatechie.kafkademoproducer.model;

import lombok.Data;

@Data
public class Event {
    private Long id;
    private String message;
}
