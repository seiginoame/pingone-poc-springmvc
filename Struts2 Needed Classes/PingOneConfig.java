package com.yourapp.oidc;

public final class PingOneConfig {
    private PingOneConfig() {}

    // TODO: set these
    public static final String ENV_ID = "YOUR_ENV_ID";
    public static final String CLIENT_ID = "YOUR_CLIENT_ID";

    // If your PingOne app is a confidential client, set secret and enable BASIC auth at /token
    public static final String CLIENT_SECRET = "YOUR_CLIENT_SECRET"; // optional if public client
    public static final boolean USE_CLIENT_SECRET_BASIC = true;       // set false if public client

    // Must match EXACTLY what you register in PingOne
    public static final String REDIRECT_URI = "http://localhost:8080/oidc/callback";

    public static String issuerBase() {
        return "https://auth.pingone.com/" + ENV_ID + "/as";
    }

    public static String authorizeEndpoint() { return issuerBase() + "/authorize"; }
    public static String tokenEndpoint()     { return issuerBase() + "/token"; }
    public static String userInfoEndpoint()  { return issuerBase() + "/userinfo"; }

    // scopes: add offline_access only if you really want refresh tokens
    public static final String SCOPE = "openid profile email";
}
