package com.digitalsociety.visitor.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import static com.digitalsociety.visitor.util.ValidationConstants.PHONE_REGEX;

@Data
public class SearchByPhoneRequest {

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = PHONE_REGEX, message = "Invalid phone number")
    private String phoneNumber;
}