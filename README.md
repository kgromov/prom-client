# prom-client

Spring Boot 4 + `RestClient` client for the Prom.ua seller API (`https://my.prom.ua/api/v1`).   
[documentation](https://public-api.docs.prom.ua/#/)

    export PROM_API_TOKEN=...   # Prom cabinet -> Settings -> API token management
    mvn test

Inject `PromApiClient` anywhere. Endpoints covered: products (list/get/by_external_id/edit/edit_by_external_id),
orders (list/get/set_status), clients (list/get), messages (list/get/set_status/reply),
groups, payment_options, delivery_options, order_status_options.
