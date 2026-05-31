package com.digitalsociety.visitor.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExtendVisitRequest {

    @NotNull(message = "New expected out time is required")
    @Future(message = "New expected out time must be in the future")
    private LocalDateTime expectedOutTime;
}