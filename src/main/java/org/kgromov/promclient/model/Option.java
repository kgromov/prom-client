package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Shared shape for payment / delivery / order-status dictionaries. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Option(Long id, String name, String title) {
}
