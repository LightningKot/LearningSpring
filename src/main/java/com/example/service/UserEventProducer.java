package com.example.service;

import com.example.event.MyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(UserEventProducer.class);
    private static final String USER_TOPIC = "my_user-events";

    @Autowired
    private KafkaTemplate<String, MyEvent> kafkaTemplate;

    public void sendUserEvent(MyEvent userEvent) {
        logger.info("Sending user event: {}", userEvent);
        kafkaTemplate.send(USER_TOPIC, userEvent);
    }

    public void sendUserCreated(String email, String username, Long userId) {
        MyEvent event = new MyEvent(email, "USER_CREATED",  userId);
        sendUserEvent(event);
    }

    public void sendUserDeleted(String email, String username, Long userId) {
        MyEvent event = new MyEvent(email, "USER_DELETED", userId);
        sendUserEvent(event);
    }
}