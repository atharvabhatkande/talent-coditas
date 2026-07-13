package com.talenta.auth.constants;

public final class AuthConstants {

    private AuthConstants() {}

    public static final String ACCOUNT = "Account";
    public static final String OTP_SENT = "OTP code sent to your email. It expires in 10 minutes.";
    public static final String LOGOUT_SUCCESS = "Logged out successfully";
    public static final String INVALID_OTP = "Invalid or expired OTP code";
    public static final String UNAUTHORIZED = "Unauthorized access";
    public static final String ADMIN_ONLY = "Admin only";
    public static final String WELCOME_MSG = "Welcome to Talenta! Request a sign-in code at the login page to get started.";
    public static final String OTP_EMAIL_TEXT = "Your Talenta sign-in code is: %s\nIt expires in 10 minutes. Do not share this code with anyone.";
    public static final String OTP_EMAIL_SUBJECT = "Your Talenta Sign-In Code";
    public static final String ACCOUNT_CREATED = "Account created successfully";
    public static final String ACCOUNT_DEACTIVATED = "Account deactivated successfully";
    public static final String ROLE_CHANGED = "Role updated successfully";
}
