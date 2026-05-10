package com.sso.client.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @AuthenticationPrincipal OAuth2User principal,
            Model model) {
        
        String username = principal != null ? principal.getName() : "Unknown";
        
        model.addAttribute("username", username);
        model.addAttribute("email", username + "@example.com");
        model.addAttribute("accessToken", "请查看浏览器开发者工具中的请求头");
        model.addAttribute("refreshToken", "存储在服务端会话中");
        model.addAttribute("idToken", "OAuth2 授权码模式");
        model.addAttribute("tokenType", "Bearer");
        model.addAttribute("tokenExpiresAt", "1小时后过期");
        model.addAttribute("attributes", principal != null ? principal.getAttributes() : null);
        model.addAttribute("authorities", principal != null ? principal.getAuthorities() : null);
        
        return "dashboard";
    }
}
