package com.preclinical.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;

import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.util.Map;

@Configuration
public class VaultConfig {

    @Value("${VAULT_TOKEN}")
    private String vaultToken;

    @Bean
    @Primary  // Make this the primary vaultTemplate bean
    public VaultTemplate vaultTemplate() {
        VaultEndpoint endpoint = VaultEndpoint.create("localhost", 8200);
        endpoint.setScheme("http");
        return new VaultTemplate(endpoint, new TokenAuthentication(vaultToken));
    }

    @PostConstruct
    public void loadGitCredentialsFromVault() {
        try {
            // Create a separate VaultTemplate instance for initialization
            VaultEndpoint endpoint = VaultEndpoint.create("localhost", 8200);
            endpoint.setScheme("http");
            VaultTemplate initVaultTemplate = new VaultTemplate(endpoint, new TokenAuthentication(vaultToken));
            
            VaultResponse response = initVaultTemplate.read("kv/data/config-service");
            
            if (response != null && response.getData() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getData().get("data");
                
                String username = (String) data.get("git.username");
                String password = (String) data.get("git.password");
                
                // Set as system properties so bootstrap.yml can use them
                System.setProperty("git.username", username);
                System.setProperty("git.password", password);
                
                System.out.println("✓ Git credentials loaded from Vault successfully");
                System.out.println("  Username: " + username);
            }
        } catch (Exception e) {
            System.err.println("✗ Failed to load Git credentials from Vault: " + e.getMessage());
            throw new RuntimeException("Failed to load Git credentials from Vault", e);
        }
    }
}
