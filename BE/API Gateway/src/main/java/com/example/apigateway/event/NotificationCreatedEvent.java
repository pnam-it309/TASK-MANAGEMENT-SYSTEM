package com.example.apigateway.event;

import com.example.apigateway.dto.NotificationDto;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class NotificationCreatedEvent extends ApplicationEvent {
    private final NotificationDto notification;

    public NotificationCreatedEvent(Object source, NotificationDto notification) {
        super(source);
        this.notification = notification;
    }
}
