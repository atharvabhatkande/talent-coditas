package com.talenta.auth.constants;

public final class EndPoints {

    private EndPoints() {}

    public static final String AUTH_BASE = "/api/auth";
    public static final String REQUEST_CODE = "/request-code";
    public static final String VERIFY_CODE = "/verify-code";
    public static final String REFRESH = "/refresh";
    public static final String LOGOUT = "/logout";
    public static final String BOOTSTRAP_ADMIN = "/bootstrap-admin";
    public static final String ADMIN_LOGIN = "/admin/login";
    public static final String ADMIN_USERS = "/admin/users";
    public static final String INTERNAL_ACCOUNTS = "/internal/accounts";

    public static final String SWAGGER_UI = "/swagger-ui/**";
    public static final String API_DOCS = "/v3/api-docs/**";
    public static final String SWAGGER_HTML = "/swagger-ui.html";
}
