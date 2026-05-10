package com.sso.auth.service;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    private final Map<String, Long> blacklistedAccessTokens = new ConcurrentHashMap<>();
    private final Map<String, Long> blacklistedRefreshTokens = new ConcurrentHashMap<>();

    public void blacklistAccessToken(String token, long expirationTime) {
        blacklistedAccessTokens.put(token, expirationTime);
    }

    public void blacklistRefreshToken(String token, long expirationTime) {
        blacklistedRefreshTokens.put(token, expirationTime);
    }

    public boolean isAccessTokenBlacklisted(String token) {
        Long expirationTime = blacklistedAccessTokens.get(token);
        if (expirationTime != null) {
            if (expirationTime > System.currentTimeMillis()) {
                return true;
            } else {
                blacklistedAccessTokens.remove(token);
            }
        }
        return false;
    }

    public boolean isRefreshTokenBlacklisted(String token) {
        Long expirationTime = blacklistedRefreshTokens.get(token);
        if (expirationTime != null) {
            if (expirationTime > System.currentTimeMillis()) {
                return true;
            } else {
                blacklistedRefreshTokens.remove(token);
            }
        }
        return false;
    }

    public void cleanupExpiredTokens() {
        long now = System.currentTimeMillis();
        blacklistedAccessTokens.entrySet().removeIf(entry -> entry.getValue() <= now);
        blacklistedRefreshTokens.entrySet().removeIf(entry -> entry.getValue() <= now);
    }

    public int getBlacklistedAccessTokenCount() {
        cleanupExpiredTokens();
        return blacklistedAccessTokens.size();
    }

    public int getBlacklistedRefreshTokenCount() {
        cleanupExpiredTokens();
        return blacklistedRefreshTokens.size();
    }
}
