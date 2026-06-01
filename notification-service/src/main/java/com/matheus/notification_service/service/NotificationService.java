package com.matheus.notification_service.service;

import org.springframework.stereotype.Service;

import com.matheus.notification_service.dto.SendAnalysisFinishedDTO;
import com.matheus.notification_service.dto.SendAnalysisReceivedDTO;
import com.matheus.notification_service.dto.SendLimitConsumedDTO;
import com.matheus.notification_service.dto.SendLimitReleasedDTO;
import com.matheus.notification_service.enums.AnalysisStatus;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationService {

    public void sendAnalysisReceived(SendAnalysisReceivedDTO input) {
        String subject = "Recebemos sua solicitação!";
        String body = String.format(
                "Olá! Sua solicitação de crédito no valor de R$ %.2f foi recebida e já está em análise.",
                input.getAmount());

        this.dispatch(input.getEmail(), subject, body);
    }

    public void sendAnalysisFinished(SendAnalysisFinishedDTO input) {
        String subject = "Atualização sobre seu Crédito";
        String message;

        if (AnalysisStatus.APPROVED.equals(input.getStatus())) {
            subject = "Crédito Aprovado!";
            message = "Boas notícias! Seu pedido de crédito foi aprovado com sucesso.";
        } else {
            message = "Seu pedido foi rejeitado. Motivo: " + input.getCause();
        }

        this.dispatch(input.getEmail(), subject, message);
    }

    public void sendLimitConsumed(SendLimitConsumedDTO input) {
        String subject = "Compra Realizada";
        String body = "Crédito utilizado no valor de R$ " + input.getAmount() + ".";

        this.dispatch(input.getEmail(), subject, body);
    }

    public void sendLimitReleased(SendLimitReleasedDTO input) {
        String subject = "Pagamento Confirmado";
        String body = "Crédito pago no valor de R$ " + input.getAmount() + ". Seu limite foi reestabelecido.";

        this.dispatch(input.getEmail(), subject, body);
    }

    private void dispatch(String email, String subject, String body) {
        log.info("--------------------------------------------------");
        log.info("DISPARANDO NOTIFICAÇÃO...");
        log.info("PARA: {}", email);
        log.info("ASSUNTO: {}", subject);
        log.info("MENSAGEM: {}", body);
        log.info("--------------------------------------------------");
    }
}