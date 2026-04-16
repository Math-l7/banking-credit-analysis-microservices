package com.matheus.credit_service.dto.notification;

import com.matheus.credit_service.enums.AnalysisStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class NotificationResultDTO {
    private String email;
    private AnalysisStatus status;
    private String cause;
}
