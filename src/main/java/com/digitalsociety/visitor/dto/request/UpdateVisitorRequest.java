package com.digitalsociety.visitor.dto.request;

import com.digitalsociety.visitor.enums.VisitType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateVisitorRequest {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid phone number")
    private String phoneNumber;

    @Size(max = 20)
    private String vehicleNumber;

    private String reasonForVisit;

    private VisitType visitType;

    @Future(message = "Expected out time must be in the future")
    private LocalDateTime expectedOutTime;
}