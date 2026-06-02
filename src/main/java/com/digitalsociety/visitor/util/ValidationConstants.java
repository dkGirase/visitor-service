package com.digitalsociety.visitor.util;

public final class ValidationConstants {

    private ValidationConstants() {}

    public static final String PHONE_REGEX  = "^[6-9]\\d{9}$";
    public static final int    MAX_NAME_LEN = 50;
    public static final int    MAX_VEHICLE  = 20;
    public static final int    MAX_PHONE    = 15;

    // Error messages
    public static final String VISITOR_NOT_FOUND      = "Visitor not found";
    public static final String ACTIVE_VISIT_EXISTS     = "Visitor already has active visit";
    public static final String INVALID_STATUS_PENDING  = "Only pending visitors can be edited";
    public static final String VISITOR_NOT_APPROVED    = "Visitor must be APPROVED before check-in";
    public static final String VISITOR_NOT_CHECKED_IN  = "Visitor has not checked in";
    public static final String VISITOR_ALREADY_OUT     = "Visitor has already checked out";
    public static final String FLAT_SOCIETY_MISMATCH   = "Flat does not belong to this society";
    public static final String GUARD_SOCIETY_MISMATCH  = "Guard does not belong to this society";
    public static final String RESIDENT_FLAT_MISMATCH  = "Resident does not belong to this flat";
}