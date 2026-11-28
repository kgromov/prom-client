package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Product(
        Long id,
        @JsonProperty("external_id") String externalId,
        String name,
        String sku,
        BigDecimal price,
        String currency,
        String presence,
        @JsonProperty("quantity_in_stock") Integer quantityInStock,
        String status) {
}
