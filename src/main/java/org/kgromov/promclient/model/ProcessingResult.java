package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/** Common response of write endpoints: processed ids + per-item errors. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProcessingResult(
        @JsonProperty("processed_ids") List<Long> processedIds,
        Map<String, Object> errors) {
}
