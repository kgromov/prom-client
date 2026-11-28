package org.kgromov.promclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentOptionsResponse(@JsonProperty("payment_options") List<Option> paymentOptions) {
}
