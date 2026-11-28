package org.kgromov.promclient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "prom.api")
public record PromApiProperties(String baseUrl, String token, String language) {
}
