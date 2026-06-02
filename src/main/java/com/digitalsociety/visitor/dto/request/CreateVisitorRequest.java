package com.digitalsociety.visitor.dto.request;

import com.digitalsociety.visitor.enums.VisitType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

import static com.digitalsociety.visitor.util.ValidationConstants.PHONE_REGEX;

@Data
public class CreateVisitorRequest {

    @NotBlank(message = "Phone number is mandatory")
    @Pattern(regexp = PHONE_REGEX, message = "Invalid phone number")
    private String phoneNumber;

    @NotBlank(message = "First name is mandatory")
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    private String imageUrl;

    @Size(max = 20)
    private String vehicleNumber;

    @NotNull(message = "Visiting flat ID is mandatory")
    private Long visitingFlatId;

    @NotNull(message = "Visit type is mandatory")
    private VisitType visitType;

    private String reasonForVisit;

    @Future(message = "Expected out time must be in the future")
    @NotNull(message = "Expected out time is mandatory")
    private LocalDateTime expectedOutTime;
}