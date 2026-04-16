package com.matheus.notification_service.config;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.matheus.notification_service.dto.SendAnalysisFinishedDTO;
import com.matheus.notification_service.dto.SendAnalysisReceivedDTO;
import com.matheus.notification_service.dto.SendLimitConsumedDTO;
import com.matheus.notification_service.dto.SendLimitReleasedDTO;
import com.matheus.notification_service.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationService notificationService;


    @RabbitListener(queues = "notification.received.queue")
    public void handleNotificationReceivedAnalysis(SendAnalysisReceivedDTO input) {
        notificationService.sendAnalysisReceived(input);
    }

    @RabbitListener(queues = "notification.finished.queue")
    public void handleNotificationFinished(SendAnalysisFinishedDTO input) {
        notificationService.sendAnalysisFinished(input);
    }

    @RabbitListener(queues = "notification.consumed.queue")
    public void handleNotificationConsumed(SendLimitConsumedDTO input) {
        notificationService.sendLimitConsumed(input);
    }

    @RabbitListener(queues = "notification.released.queue")
    public void handleNotificationReleased(SendLimitReleasedDTO input) {
        notificationService.sendLimitReleased(input);
    }
    
}
