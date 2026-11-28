package org.kgromov.promclient.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kgromov.promclient.model.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

class PromApiClientTest {

    private static final String BASE = "https://my.prom.ua/api/v1";

    private MockRestServiceServer server;
    private PromApiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer test-token");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new PromApiClient(builder.build());
    }

    private static org.springframework.test.web.client.ResponseCreator json(String body) {
        return withSuccess(body, MediaType.APPLICATION_JSON);
    }

    // ---------- products ----------

    @Test
    void listProducts() {
        server.expect(requestTo(BASE + "/products/list?limit=10&last_id=5&group_id=7"))
                .andExpect(method(GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer test-token"))
                .andRespond(json("""
                        {"products":[{"id":1,"external_id":"ext-1","name":"Phone","sku":"S1",
                        "price":199.99,"currency":"UAH","presence":"available","quantity_in_stock":3,
                        "status":"on_display","unknown_field":"ignored"}]}"""));

        ProductsResponse response = client.listProducts(10, 5L, 7L);

        assertThat(response.products()).hasSize(1);
        Product p = response.products().getFirst();
        assertThat(p.id()).isEqualTo(1L);
        assertThat(p.externalId()).isEqualTo("ext-1");
        assertThat(p.price()).isEqualByComparingTo(new BigDecimal("199.99"));
        assertThat(p.quantityInStock()).isEqualTo(3);
        server.verify();
    }

    @Test
    void listProducts_withoutParams_omitsQueryString() {
        server.expect(requestTo(BASE + "/products/list"))
                .andExpect(method(GET))
                .andRespond(json("{\"products\":[]}"));

        assertThat(client.listProducts(null, null, null).products()).isEmpty();
        server.verify();
    }

    @Test
    void getProduct() {
        server.expect(requestTo(BASE + "/products/42"))
                .andExpect(method(GET))
                .andRespond(json("{\"product\":{\"id\":42,\"name\":\"Laptop\"}}"));

        ProductResponse response = client.getProduct(42);

        assertThat(response.product().id()).isEqualTo(42L);
        assertThat(response.product().name()).isEqualTo("Laptop");
        server.verify();
    }

    @Test
    void getProductByExternalId() {
        server.expect(requestTo(BASE + "/products/by_external_id/ext-9"))
                .andExpect(method(GET))
                .andRespond(json("{\"product\":{\"id\":9,\"external_id\":\"ext-9\"}}"));

        assertThat(client.getProductByExternalId("ext-9").product().externalId()).isEqualTo("ext-9");
        server.verify();
    }

    @Test
    void editProducts() {
        server.expect(requestTo(BASE + "/products/edit"))
                .andExpect(method(POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].presence").value("available"))
                .andExpect(jsonPath("$[0].external_id").doesNotExist())
                .andRespond(json("{\"processed_ids\":[1],\"errors\":{}}"));

        ProcessingResult result = client.editProducts(
                List.of(new ProductUpdate(1L, null, "available", new BigDecimal("10.5"), null, null)));

        assertThat(result.processedIds()).containsExactly(1L);
        assertThat(result.errors()).isEmpty();
        server.verify();
    }

    @Test
    void editProductsByExternalId() {
        server.expect(requestTo(BASE + "/products/edit_by_external_id"))
                .andExpect(method(POST))
                .andExpect(jsonPath("$[0].external_id").value("ext-1"))
                .andExpect(jsonPath("$[0].id").doesNotExist())
                .andRespond(json("{\"processed_ids\":[11],\"errors\":{}}"));

        ProcessingResult result = client.editProductsByExternalId(
                List.of(new ProductUpdate(null, "ext-1", null, null, null, 5)));

        assertThat(result.processedIds()).containsExactly(11L);
        server.verify();
    }

    // ---------- orders ----------

    @Test
    void listOrders() {
        server.expect(requestTo(BASE + "/orders/list?status=pending&date_from=2026-01-01&date_to=2026-02-01&limit=50&last_id=3"))
                .andExpect(method(GET))
                .andRespond(json("""
                        {"orders":[{"id":100,"date_created":"2026-01-02T10:00:00","status":"pending",
                        "price":"1000 грн","client_first_name":"Ivan","client_last_name":"Petrenko"}]}"""));

        OrdersResponse response = client.listOrders("pending", "2026-01-01", "2026-02-01", 50, 3L);

        assertThat(response.orders()).singleElement().satisfies(o -> {
            assertThat(o.id()).isEqualTo(100L);
            assertThat(o.status()).isEqualTo("pending");
            assertThat(o.clientFirstName()).isEqualTo("Ivan");
        });
        server.verify();
    }

    @Test
    void getOrder() {
        server.expect(requestTo(BASE + "/orders/100"))
                .andExpect(method(GET))
                .andRespond(json("{\"order\":{\"id\":100,\"status\":\"received\",\"email\":\"a@b.ua\"}}"));

        OrderResponse response = client.getOrder(100);

        assertThat(response.order().email()).isEqualTo("a@b.ua");
        server.verify();
    }

    @Test
    void setOrderStatus() {
        server.expect(requestTo(BASE + "/orders/set_status"))
                .andExpect(method(POST))
                .andExpect(jsonPath("$.status").value("canceled"))
                .andExpect(jsonPath("$.ids[0]").value(100))
                .andExpect(jsonPath("$.cancellation_reason").value("not_available"))
                .andExpect(jsonPath("$.cancellation_text").doesNotExist())
                .andRespond(json("{\"processed_ids\":[100],\"errors\":{}}"));

        ProcessingResult result = client.setOrderStatus(
                new SetOrderStatusRequest("canceled", List.of(100L), "not_available", null));

        assertThat(result.processedIds()).containsExactly(100L);
        server.verify();
    }

    // ---------- clients ----------

    @Test
    void listClients() {
        server.expect(requestTo(BASE + "/clients/list?limit=20"))
                .andExpect(method(GET))
                .andRespond(json("{\"clients\":[{\"id\":5,\"client_full_name\":\"Ivan Petrenko\",\"phone\":\"+380501112233\"}]}"));

        ClientsResponse response = client.listClients(20, null);

        assertThat(response.clients()).singleElement().satisfies(c -> {
            assertThat(c.id()).isEqualTo(5L);
            assertThat(c.fullName()).isEqualTo("Ivan Petrenko");
        });
        server.verify();
    }

    @Test
    void getClient() {
        server.expect(requestTo(BASE + "/clients/5"))
                .andExpect(method(GET))
                .andRespond(json("{\"client\":{\"id\":5,\"email\":\"ivan@example.com\"}}"));

        assertThat(client.getClient(5).client().email()).isEqualTo("ivan@example.com");
        server.verify();
    }

    // ---------- messages ----------

    @Test
    void listMessages() {
        server.expect(requestTo(BASE + "/messages/list?status=unread&limit=10"))
                .andExpect(method(GET))
                .andRespond(json("{\"messages\":[{\"id\":7,\"status\":\"unread\",\"message\":\"Hello\"}]}"));

        MessagesResponse response = client.listMessages("unread", null, null, 10, null);

        assertThat(response.messages()).singleElement().satisfies(m -> {
            assertThat(m.id()).isEqualTo(7L);
            assertThat(m.message()).isEqualTo("Hello");
        });
        server.verify();
    }

    @Test
    void getMessage() {
        server.expect(requestTo(BASE + "/messages/7"))
                .andExpect(method(GET))
                .andRespond(json("{\"message\":{\"id\":7,\"status\":\"read\",\"message\":\"Hi\"}}"));

        assertThat(client.getMessage(7).message().status()).isEqualTo("read");
        server.verify();
    }

    @Test
    void setMessageStatus() {
        server.expect(requestTo(BASE + "/messages/set_status"))
                .andExpect(method(POST))
                .andExpect(jsonPath("$.status").value("read"))
                .andExpect(jsonPath("$.ids[0]").value(7))
                .andRespond(json("{\"processed_ids\":[7],\"errors\":{}}"));

        ProcessingResult result = client.setMessageStatus(new SetMessageStatusRequest("read", List.of(7L)));

        assertThat(result.processedIds()).containsExactly(7L);
        server.verify();
    }

    @Test
    void replyToMessage() {
        server.expect(requestTo(BASE + "/messages/reply"))
                .andExpect(method(POST))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.message").value("Thanks!"))
                .andRespond(json("{\"status\":\"success\",\"id\":7}"));

        var response = client.replyToMessage(new ReplyMessageRequest(7L, "Thanks!"));

        assertThat(response).containsEntry("status", "success");
        server.verify();
    }

    // ---------- dictionaries ----------

    @Test
    void listGroups() {
        server.expect(requestTo(BASE + "/groups/list"))
                .andExpect(method(GET))
                .andRespond(json("{\"groups\":[{\"id\":1,\"name\":\"Phones\",\"description\":\"d\"}]}"));

        assertThat(client.listGroups().groups()).singleElement()
                .satisfies(g -> assertThat(g.name()).isEqualTo("Phones"));
        server.verify();
    }

    @Test
    void listPaymentOptions() {
        server.expect(requestTo(BASE + "/payment_options/list"))
                .andExpect(method(GET))
                .andRespond(json("{\"payment_options\":[{\"id\":1,\"name\":\"Cash\"}]}"));

        assertThat(client.listPaymentOptions().paymentOptions()).singleElement()
                .satisfies(o -> assertThat(o.name()).isEqualTo("Cash"));
        server.verify();
    }

    @Test
    void listDeliveryOptions() {
        server.expect(requestTo(BASE + "/delivery_options/list"))
                .andExpect(method(GET))
                .andRespond(json("{\"delivery_options\":[{\"id\":2,\"name\":\"Nova Poshta\"}]}"));

        assertThat(client.listDeliveryOptions().deliveryOptions()).singleElement()
                .satisfies(o -> assertThat(o.id()).isEqualTo(2L));
        server.verify();
    }

    @Test
    void listOrderStatusOptions() {
        server.expect(requestTo(BASE + "/order_status_options/list"))
                .andExpect(method(GET))
                .andRespond(json("{\"order_status_options\":[{\"id\":1,\"name\":\"pending\",\"title\":\"Pending\"}]}"));

        assertThat(client.listOrderStatusOptions().orderStatusOptions()).singleElement()
                .satisfies(o -> assertThat(o.title()).isEqualTo("Pending"));
        server.verify();
    }

    // ---------- errors ----------

    @Test
    void unauthorized_isPropagatedAsHttpClientErrorException() {
        server.expect(requestTo(BASE + "/groups/list")).andRespond(withStatus(UNAUTHORIZED));

        assertThatThrownBy(() -> client.listGroups())
                .isInstanceOf(HttpClientErrorException.Unauthorized.class);
    }
}
