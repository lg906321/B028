package com.sso.client.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("/public")
    public ResponseEntity<Map<String, Object>> publicEndpoint() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "这是公开接口，无需认证");
        result.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/protected")
    public ResponseEntity<Map<String, Object>> protectedEndpoint(@AuthenticationPrincipal Object principal) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "这是受保护的接口，需要认证");
        result.put("timestamp", Instant.now().toString());
        
        result.put("principal", principal != null ? principal.toString() : "null");
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminEndpoint(@AuthenticationPrincipal Object principal) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "这是管理员接口，需要 ADMIN 角色");
        result.put("timestamp", Instant.now().toString());
        result.put("principal", principal.toString());
        return ResponseEntity.ok(result);
    }
}
