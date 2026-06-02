package com.digitalsociety.visitor.dto.request;

import com.digitalsociety.visitor.enums.VisitType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

import static com.digitalsociety.visitor.util.ValidationConstants.PHONE_REGEX;

@Data
public class UpdateVisitorRequest {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Pattern(regexp = PHONE_REGEX, message = "Invalid phone number")
    private String phoneNumber;

    @Size(max = 20)
    private String vehicleNumber;

    private String reasonForVisit;

    private VisitType visitType;

    @Future(message = "Expected out time must be in the future")
    private LocalDateTime expectedOutTime;
}