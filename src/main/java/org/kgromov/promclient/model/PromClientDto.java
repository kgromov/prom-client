package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PromClientDto(
        Long id,
        @JsonProperty("client_full_name") String fullName,
        String phone,
        String email) {
}
