package com.yourapp.oidc;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserInfo {
    private String sub;

    private String email;

    @JsonProperty("email_verified")
    private Boolean emailVerified;

    @JsonProperty("preferred_username")
    private String preferredUsername;

    private String name;
    private String given_name;
    private String family_name;

    public String getSub() { return sub; }
    public String getEmail() { return email; }
    public Boolean getEmailVerified() { return emailVerified; }
    public String getPreferredUsername() { return preferredUsername; }
    public String getName() { return name; }
    public String getGiven_name() { return given_name; }
    public String getFamily_name() { return family_name; }
}
