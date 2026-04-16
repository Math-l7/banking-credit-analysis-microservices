package com.matheus.notification_service.dto;

import com.matheus.notification_service.enums.AnalysisStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class SendAnalysisFinishedDTO {
    private String email;
    private AnalysisStatus status;
    private String cause;
}
