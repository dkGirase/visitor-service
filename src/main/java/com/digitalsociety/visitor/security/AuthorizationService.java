package com.digitalsociety.visitor.security;

import com.digitalsociety.visitor.enums.UserRole;
import com.digitalsociety.visitor.exception.VisitorException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {

    public VisitorPrincipal getCurrentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof VisitorPrincipal)) {
            throw new VisitorException("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
        return (VisitorPrincipal) auth.getPrincipal();
    }

    public void requireRole(UserRole... allowedRoles) {
        VisitorPrincipal principal = getCurrentPrincipal();
        String currentRole = principal.getRole();
        for (UserRole role : allowedRoles) {
            if (role.name().equals(currentRole)) return;
        }
        throw new VisitorException("Access denied: insufficient role", HttpStatus.FORBIDDEN);
    }

    public boolean hasRole(UserRole role) {
        try {
            VisitorPrincipal principal = getCurrentPrincipal();
            return role.name().equals(principal.getRole());
        } catch (Exception e) {
            return false;
        }
    }

    public Long getCurrentUserId() {
        return getCurrentPrincipal().getUserId();
    }

    public Long getCurrentSocietyId() {
        return getCurrentPrincipal().getSocietyId();
    }

    public String getCurrentRole() {
        return getCurrentPrincipal().getRole();
    }
}