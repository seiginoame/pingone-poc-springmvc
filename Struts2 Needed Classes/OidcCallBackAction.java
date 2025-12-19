package com.yourapp.oidc;

import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class OidcCallbackAction extends ActionSupport implements ServletRequestAware {
    private HttpServletRequest request;

    @Override
    public String execute() throws Exception {
        String code = request.getParameter("code");
        String state = request.getParameter("state");
        String error = request.getParameter("error");

        if (error != null) {
            // PingOne may redirect with error params
            addActionError("OIDC error: " + error);
            return ERROR;
        }
        if (code == null || state == null) {
            addActionError("Missing code/state");
            return ERROR;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            addActionError("Session missing (state/verifier not found)");
            return ERROR;
        }

        String expectedState = (String) session.getAttribute("OIDC_STATE");
        String verifier = (String) session.getAttribute("OIDC_VERIFIER");

        if (expectedState == null || verifier == null || !expectedState.equals(state)) {
            addActionError("Invalid state (possible CSRF or session loss)");
            return ERROR;
        }

        // One-time use: clear them so refresh/back doesn't reuse them
        session.removeAttribute("OIDC_STATE");
        session.removeAttribute("OIDC_VERIFIER");

        // Exchange code -> tokens
        TokenResponse tokens = OidcHttpClient.callTokenEndpoint(code, verifier);

        // Fetch user info
        UserInfo userInfo = OidcHttpClient.callUserInfo(tokens.getAccessToken());

        // >>> Map PingOne identity into your legacy session user object <<<
        // Example: store userInfo directly, or look up user in your DB:
        session.setAttribute("PINGONE_USERINFO", userInfo);
        session.setAttribute("ACCESS_TOKEN", tokens.getAccessToken());
        session.setAttribute("ID_TOKEN", tokens.getIdToken());

        // Only store refresh token if you requested offline_access and truly need it:
        if (tokens.getRefreshToken() != null) {
            session.setAttribute("REFRESH_TOKEN", tokens.getRefreshToken());
        }

        // Redirect to original target or home
        String target = (String) session.getAttribute("POST_LOGIN_TARGET");
        if (target != null) {
            session.removeAttribute("POST_LOGIN_TARGET");
            request.setAttribute("redirectUrl", target);
            return "redirectToTarget";
        }

        request.setAttribute("redirectUrl", "/");
        return "redirectToTarget";
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }
}
