package com.yourapp.oidc;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public final class OidcHttpClient {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private OidcHttpClient() {}

    public static TokenResponse callTokenEndpoint(String code, String codeVerifier) throws IOException {
        String body = formUrlEncoded(new String[][]{
                {"grant_type", "authorization_code"},
                {"code", code},
                {"redirect_uri", PingOneConfig.REDIRECT_URI},
                {"client_id", PingOneConfig.CLIENT_ID},
                {"code_verifier", codeVerifier}
        });

        HttpURLConnection conn = (HttpURLConnection) new URL(PingOneConfig.tokenEndpoint()).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setRequestProperty("Accept", "application/json");

        // Confidential client authentication at token endpoint (recommended for server apps)
        if (PingOneConfig.USE_CLIENT_SECRET_BASIC) {
            String basic = PingOneConfig.CLIENT_ID + ":" + PingOneConfig.CLIENT_SECRET;
            String auth = Base64.getEncoder().encodeToString(basic.getBytes(StandardCharsets.UTF_8));
            conn.setRequestProperty("Authorization", "Basic " + auth);
        }

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        String response = readAll(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());

        if (status < 200 || status >= 300) {
            throw new IOException("Token endpoint failed: HTTP " + status + " body=" + response);
        }

        return MAPPER.readValue(response, TokenResponse.class);
    }

    public static UserInfo callUserInfo(String accessToken) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(PingOneConfig.userInfoEndpoint()).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);

        int status = conn.getResponseCode();
        String response = readAll(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());

        if (status < 200 || status >= 300) {
            throw new IOException("UserInfo endpoint failed: HTTP " + status + " body=" + response);
        }

        return MAPPER.readValue(response, UserInfo.class);
    }

    private static String formUrlEncoded(String[][] pairs) throws UnsupportedEncodingException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pairs.length; i++) {
            if (i > 0) sb.append("&");
            sb.append(URLEncoder.encode(pairs[i][0], "UTF-8"))
              .append("=")
              .append(URLEncoder.encode(pairs[i][1], "UTF-8"));
        }
        return sb.toString();
    }

    private static String readAll(InputStream is) throws IOException {
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
}
