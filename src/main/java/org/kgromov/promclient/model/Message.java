package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Message(
        Long id,
        String status,
        @JsonProperty("date_created") String dateCreated,
        String message,
        String phone) {
}
