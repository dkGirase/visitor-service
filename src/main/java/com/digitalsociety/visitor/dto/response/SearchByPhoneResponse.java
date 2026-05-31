package com.digitalsociety.visitor.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchByPhoneResponse {
    private boolean found;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String imageUrl;
    private String vehicleNumber;
}