package com.digitalsociety.visitor.dto.request;

import com.digitalsociety.visitor.enums.VisitType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

import static com.digitalsociety.visitor.util.ValidationConstants.PHONE_REGEX;
import static com.digitalsociety.visitor.util.ValidationConstants.VEHICLE_REGEX;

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

    // ✅ Vehicle number is mandatory.
    //    Accepts either "0" (no vehicle) or a valid Indian vehicle number.
    //    Valid formats: MH12AB1234 / MH-12-AB-1234 / MH 12 AB 1234
    @NotBlank(message = "Vehicle number is mandatory. Enter '0' if no vehicle")
    @Pattern(
            regexp = VEHICLE_REGEX ,
            message = "Enter a valid vehicle number (e.g. MH12AB1234) or '0' if no vehicle"
    )
    private String vehicleNumber;

    @NotNull(message = "Visit type is mandatory")
    private VisitType visitType;

    // ✅ Reason is now mandatory
    @NotBlank(message = "Reason for visit is mandatory")
    private String reasonForVisit;

    @NotNull(message = "Visiting flat ID is mandatory")
    private Long visitingFlatId;

    @Future(message = "Expected out time must be in the future")
    @NotNull(message = "Expected out time is mandatory")
    private LocalDateTime expectedOutTime;
}