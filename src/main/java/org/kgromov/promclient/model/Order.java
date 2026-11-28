package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Order(
        Long id,
        @JsonProperty("date_created") String dateCreated,
        String status,
        String price,
        @JsonProperty("client_first_name") String clientFirstName,
        @JsonProperty("client_last_name") String clientLastName,
        String phone,
        String email,
        @JsonProperty("delivery_address") String deliveryAddress) {
}
