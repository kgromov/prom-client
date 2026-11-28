package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/** Item for POST /products/edit (use id) or /products/edit_by_external_id (use externalId). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductUpdate(
        Long id,
        @JsonProperty("external_id") String externalId,
        String presence,
        BigDecimal price,
        String status,
        @JsonProperty("quantity_in_stock") Integer quantityInStock) {
}
