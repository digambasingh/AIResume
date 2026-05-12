package com.digambarsoftwaresolutions.notification.consumer;

import com.digambarsoftwaresolutions.notification.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ResumeEventConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consumeResumeEvent(Map<String, Object> message) {
        System.out.println("Received RabbitMQ Message in Notification Service: " + message);
        
        Long resumeId = ((Number) message.get("resumeId")).longValue();
        Long userId = ((Number) message.get("userId")).longValue();
        String title = (String) message.get("title");
        String action = (String) message.get("action");

        // Logic to send notification (email, websocket, etc.)
        sendNotification(userId, "Your resume '" + title + "' has been " + action.toLowerCase() + " successfully.");
    }

    private void sendNotification(Long userId, String content) {
        // In a real app, this would save to DB or send via SMTP/Firebase
        System.out.println("NOTIFYING USER " + userId + ": " + content);
    }
}
