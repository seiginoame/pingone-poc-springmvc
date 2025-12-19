package com.yourapp.oidc;

import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class OidcLoginAction extends ActionSupport implements ServletRequestAware {
    private HttpServletRequest request;
    private String redirectUrl;

    @Override
    public String execute() throws Exception {
        HttpSession session = request.getSession(true);

        String state = PkceUtil.generateState();
        String verifier = PkceUtil.generateCodeVerifier();
        String challenge = PkceUtil.codeChallengeS256(verifier);

        session.setAttribute("OIDC_STATE", state);
        session.setAttribute("OIDC_VERIFIER", verifier);

        // optional: store where user wanted to go
        String target = request.getParameter("target");
        if (target != null && target.startsWith("/")) {
            session.setAttribute("POST_LOGIN_TARGET", target);
        }

        redirectUrl = PingOneConfig.authorizeEndpoint()
                + "?client_id=" + enc(PingOneConfig.CLIENT_ID)
                + "&response_type=code"
                + "&scope=" + enc(PingOneConfig.SCOPE)
                + "&redirect_uri=" + enc(PingOneConfig.REDIRECT_URI)
                + "&state=" + enc(state)
                + "&code_challenge=" + enc(challenge)
                + "&code_challenge_method=S256";

        return "redirect";
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    public String getRedirectUrl() { return redirectUrl; }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }
}
