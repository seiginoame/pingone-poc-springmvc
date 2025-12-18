package com.example.pingoneexplicit;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        String userName = oidcUser.getFullName();
        if (userName == null || userName.trim().isEmpty()) userName = oidcUser.getPreferredUsername();
        if (userName == null || userName.trim().isEmpty()) userName = oidcUser.getSubject();

        model.addAttribute("userName", userName);
        model.addAttribute("claims", oidcUser.getClaims());
        return "profile";
    }
}
