package org.kgromov.promclient.client;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.kgromov.promclient.model.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Thin RestClient-based wrapper over <a href="https://public-api.docs.prom.ua/">...</a> */
@Component
public class PromApiClient {

    private final RestClient rest;

    public PromApiClient(RestClient promRestClient) {
        this.rest = promRestClient;
    }

    // ---------------- Products ----------------

    public ProductsResponse listProducts(Integer limit, Long lastId, Long groupId) {
        return rest.get()
                .uri(u -> u.path("/products/list")
                        .queryParamIfPresent("limit", Optional.ofNullable(limit))
                        .queryParamIfPresent("last_id", Optional.ofNullable(lastId))
                        .queryParamIfPresent("group_id", Optional.ofNullable(groupId))
                        .build())
                .retrieve()
                .body(ProductsResponse.class);
    }

    public ProductResponse getProduct(long id) {
        return rest.get().uri("/products/{id}", id).retrieve().body(ProductResponse.class);
    }

    public ProductResponse getProductByExternalId(String externalId) {
        return rest.get().uri("/products/by_external_id/{id}", externalId)
                .retrieve().body(ProductResponse.class);
    }

    public ProcessingResult editProducts(List<ProductUpdate> updates) {
        return post("/products/edit", updates, ProcessingResult.class);
    }

    public ProcessingResult editProductsByExternalId(List<ProductUpdate> updates) {
        return post("/products/edit_by_external_id", updates, ProcessingResult.class);
    }

    // ---------------- Orders ----------------

    public OrdersResponse listOrders(String status, String dateFrom, String dateTo, Integer limit, Long lastId) {
        return rest.get()
                .uri(u -> u.path("/orders/list")
                        .queryParamIfPresent("status", Optional.ofNullable(status))
                        .queryParamIfPresent("date_from", Optional.ofNullable(dateFrom))
                        .queryParamIfPresent("date_to", Optional.ofNullable(dateTo))
                        .queryParamIfPresent("limit", Optional.ofNullable(limit))
                        .queryParamIfPresent("last_id", Optional.ofNullable(lastId))
                        .build())
                .retrieve()
                .body(OrdersResponse.class);
    }

    public OrderResponse getOrder(long id) {
        return rest.get().uri("/orders/{id}", id).retrieve().body(OrderResponse.class);
    }

    public ProcessingResult setOrderStatus(SetOrderStatusRequest request) {
        return post("/orders/set_status", request, ProcessingResult.class);
    }

    // ---------------- Clients ----------------

    public ClientsResponse listClients(Integer limit, Long lastId) {
        return rest.get()
                .uri(u -> u.path("/clients/list")
                        .queryParamIfPresent("limit", Optional.ofNullable(limit))
                        .queryParamIfPresent("last_id", Optional.ofNullable(lastId))
                        .build())
                .retrieve()
                .body(ClientsResponse.class);
    }

    public ClientResponse getClient(long id) {
        return rest.get().uri("/clients/{id}", id).retrieve().body(ClientResponse.class);
    }

    // ---------------- Messages ----------------

    public MessagesResponse listMessages(String status, String dateFrom, String dateTo, Integer limit, Long lastId) {
        return rest.get()
                .uri(u -> u.path("/messages/list")
                        .queryParamIfPresent("status", Optional.ofNullable(status))
                        .queryParamIfPresent("date_from", Optional.ofNullable(dateFrom))
                        .queryParamIfPresent("date_to", Optional.ofNullable(dateTo))
                        .queryParamIfPresent("limit", Optional.ofNullable(limit))
                        .queryParamIfPresent("last_id", Optional.ofNullable(lastId))
                        .build())
                .retrieve()
                .body(MessagesResponse.class);
    }

    public MessageResponse getMessage(long id) {
        return rest.get().uri("/messages/{id}", id).retrieve().body(MessageResponse.class);
    }

    public ProcessingResult setMessageStatus(SetMessageStatusRequest request) {
        return post("/messages/set_status", request, ProcessingResult.class);
    }

    public Map<String, Object> replyToMessage(ReplyMessageRequest request) {
        return rest.post().uri("/messages/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    // ---------------- Dictionaries ----------------

    public GroupsResponse listGroups() {
        return rest.get().uri("/groups/list").retrieve().body(GroupsResponse.class);
    }

    public PaymentOptionsResponse listPaymentOptions() {
        return rest.get().uri("/payment_options/list").retrieve().body(PaymentOptionsResponse.class);
    }

    public DeliveryOptionsResponse listDeliveryOptions() {
        return rest.get().uri("/delivery_options/list").retrieve().body(DeliveryOptionsResponse.class);
    }

    public OrderStatusOptionsResponse listOrderStatusOptions() {
        return rest.get().uri("/order_status_options/list").retrieve().body(OrderStatusOptionsResponse.class);
    }

    private <T> T post(String path, Object body, Class<T> type) {
        return rest.post().uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }
}
