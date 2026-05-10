package com.sso.auth.handler;

import com.sso.auth.service.SocialUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class SocialLoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private SocialUserService socialUserService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                         HttpServletResponse response,
                                         Authentication authentication) throws ServletException, IOException {
        
        if (authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            
            String clientRegistrationId = getClientRegistrationId(request);
            
            SocialUserService.SocialUser socialUser = socialUserService.findOrCreateUser(
                    clientRegistrationId, oauth2User);
            
            UserDetails userDetails = User.withUsername(socialUser.getUsername())
                    .password("")
                    .roles(socialUser.getRole())
                    .build();
            
            request.getSession().setAttribute("SOCIAL_USER", socialUser);
        }
        
        super.onAuthenticationSuccess(request, response, authentication);
    }

    private String getClientRegistrationId(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.contains("/github")) {
            return "github";
        } else if (uri.contains("/google")) {
            return "google";
        } else if (uri.contains("/gitee")) {
            return "gitee";
        }
        return "unknown";
    }
}
