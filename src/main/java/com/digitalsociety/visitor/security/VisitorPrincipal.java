package com.digitalsociety.visitor.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VisitorPrincipal {
    private Long userId;
    private String role;
    private Long societyId;
}