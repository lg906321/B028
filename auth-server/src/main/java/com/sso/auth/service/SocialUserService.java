package com.sso.auth.service;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SocialUserService {

    private final Map<String, SocialUser> socialUsers = new ConcurrentHashMap<>();

    public SocialUser findOrCreateUser(String provider, OAuth2User oauth2User) {
        String providerId = extractProviderId(provider, oauth2User.getAttributes());
        String key = provider + "_" + providerId;
        
        return socialUsers.computeIfAbsent(key, k -> {
            SocialUser user = new SocialUser();
            user.setProvider(provider);
            user.setProviderId(providerId);
            user.setUsername(extractUsername(provider, oauth2User.getAttributes()));
            user.setEmail(extractEmail(provider, oauth2User.getAttributes()));
            user.setAvatar(extractAvatar(provider, oauth2User.getAttributes()));
            user.setRole("USER");
            return user;
        });
    }

    private String extractProviderId(String provider, Map<String, Object> attributes) {
        switch (provider) {
            case "github":
                return String.valueOf(attributes.get("id"));
            case "google":
                return (String) attributes.get("sub");
            case "gitee":
                return String.valueOf(attributes.get("id"));
            default:
                return String.valueOf(attributes.get("id"));
        }
    }

    private String extractUsername(String provider, Map<String, Object> attributes) {
        switch (provider) {
            case "github":
                return (String) attributes.get("login");
            case "google":
                return (String) attributes.get("name");
            case "gitee":
                return (String) attributes.get("login");
            default:
                return (String) attributes.get("name");
        }
    }

    private String extractEmail(String provider, Map<String, Object> attributes) {
        String email = (String) attributes.get("email");
        if (email == null || email.isEmpty()) {
            return extractUsername(provider, attributes) + "@" + provider + ".com";
        }
        return email;
    }

    private String extractAvatar(String provider, Map<String, Object> attributes) {
        switch (provider) {
            case "github":
                return (String) attributes.get("avatar_url");
            case "google":
                return (String) attributes.get("picture");
            case "gitee":
                return (String) attributes.get("avatar_url");
            default:
                return (String) attributes.get("avatar_url");
        }
    }

    public static class SocialUser {
        private String provider;
        private String providerId;
        private String username;
        private String email;
        private String avatar;
        private String role;

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getProviderId() {
            return providerId;
        }

        public void setProviderId(String providerId) {
            this.providerId = providerId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}
