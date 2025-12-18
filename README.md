# PingOne + Spring MVC (explicit OAuth2/OIDC endpoint config)

This project uses Spring Boot 2.7.18 (Java 8) + Spring Security OAuth2 Client (`oauth2Login`) to authenticate users via PingOne using the Authorization Code flow.

## PingOne console setup
Create an OIDC Application in PingOne and set the Redirect URI to exactly:

- `http://localhost:8080/login/oauth2/code/pingone`

If you use ngrok, set it to:

- `https://YOUR_NGROK_DOMAIN/login/oauth2/code/pingone`

Ensure your app allows scopes you request: `openid profile email`.

## Configure this app
Edit `src/main/resources/application.yml` and set:
- `client-id`
- `client-secret`
- Replace `ENV_ID` in all provider endpoints.

### Validate the endpoints
PingOne publishes the source of truth at:
- `https://auth.pingone.com/<ENV_ID>/as/.well-known/openid-configuration`

Compare the JSON fields with the URIs in `application.yml`:
- `authorization_endpoint`
- `token_endpoint`
- `userinfo_endpoint`
- `jwks_uri`

## Run
```bash
mvn spring-boot:run
```

Open:
- http://localhost:8080/
- http://localhost:8080/profile
