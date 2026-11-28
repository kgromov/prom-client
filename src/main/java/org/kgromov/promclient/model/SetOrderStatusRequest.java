package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SetOrderStatusRequest(
        String status,
        List<Long> ids,
        @JsonProperty("cancellation_reason") String cancellationReason,
        @JsonProperty("cancellation_text") String cancellationText) {
}
