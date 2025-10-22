package com.preclinical.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DebugController {
    
    @Value("${git.username:NOT_FOUND}")
    private String gitUsername;
    
    @Value("${git.password:NOT_FOUND}")
    private String gitPassword;
    
    @GetMapping("/debug/git-credentials")
    public Map<String, String> debugCredentials() {
        Map<String, String> response = new HashMap<>();
        response.put("username", gitUsername);
        response.put("password_present", gitPassword.equals("NOT_FOUND") ? "NO" : "YES");
        response.put("password_length", String.valueOf(gitPassword.length()));
        response.put("password_first_4_chars", gitPassword.length() > 4 ? gitPassword.substring(0, 4) : "TOO_SHORT");
        return response;
    }
}