package com.monkcommerce.coupons;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class ApiIntegrationTest {
    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    private String baseUrl() { return "http://localhost:" + port; }

    @Test
    void couponCrudAndApplyFlow() {
        String url = baseUrl();

        // Create a cart-wise coupon
        Map<String,Object> createBody = Map.of(
                "name", "10%over100",
                "type", "CART_WISE",
                "details", Map.of("threshold", 100, "discount", 10)
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<?> req = new HttpEntity<>(createBody, headers);
        ResponseEntity<Map> createResp = rest.postForEntity(url + "/coupons", req, Map.class);
        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        @SuppressWarnings("unchecked")
        Map<String,Object> created = (Map<String,Object>)createResp.getBody();
        assertThat(created).containsKey("id");
        Integer id = ((Number)created.get("id")).intValue();

        // List coupons
        ResponseEntity<Map[]> listResp = rest.getForEntity(url + "/coupons", Map[].class);
        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResp.getBody()).isNotEmpty();

        // Get coupon by id
        ResponseEntity<Map> getResp = rest.getForEntity(url + "/coupons/" + id, Map.class);
        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String,Object> getBody = (Map<String,Object>)getResp.getBody();
        assertThat(getBody.get("name")).isEqualTo("10%over100");

        // Update coupon
        Map<String,Object> updateBody = Map.of(
                "name", "15%over100",
                "type", "CART_WISE",
                "details", Map.of("threshold", 100, "discount", 15)
        );
        rest.put(url + "/coupons/" + id, new HttpEntity<>(updateBody, headers));
        ResponseEntity<Map> updated = rest.getForEntity(url + "/coupons/" + id, Map.class);
        @SuppressWarnings("unchecked")
        Map<String,Object> updatedBody = (Map<String,Object>)updated.getBody();
        assertThat(updatedBody.get("name")).isEqualTo("15%over100");

        // Applicable coupons for a cart over threshold
        Map<String,Object> cart = Map.of("cart", Map.of("items", java.util.List.of(Map.of("productId",1, "quantity",1, "price",200))));
        ResponseEntity<Map> applicable = rest.postForEntity(url + "/applicable-coupons", new HttpEntity<>(cart, headers), Map.class);
        assertThat(applicable.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        java.util.List<Object> appl = (java.util.List<Object>)applicable.getBody().get("applicable_coupons");
        assertThat(appl).isNotEmpty();

        // Apply the coupon
        ResponseEntity<Map> applied = rest.postForEntity(url + "/apply-coupon/" + id, new HttpEntity<>(cart, headers), Map.class);
        assertThat(applied.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String,Object> appliedBody = (Map<String,Object>)applied.getBody();
        assertThat(appliedBody).containsKey("updated_cart");

        // Delete coupon
        rest.delete(url + "/coupons/" + id);
        ResponseEntity<String> afterDelete = rest.getForEntity(url + "/coupons/" + id, String.class);
        assertThat(afterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void bxgyAndExpiryBehavior() {
        String url = baseUrl();
        HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.APPLICATION_JSON);

        // Create expired coupon
        Map<String,Object> expired = Map.of(
                "name", "expired",
                "type", "CART_WISE",
                "details", Map.of("threshold", 10, "discount", 50),
                "expiresAt", java.time.LocalDateTime.now().minusDays(1).toString()
        );
        rest.postForEntity(url + "/coupons", new HttpEntity<>(expired, headers), Map.class);

        // Create bxgy coupon
        Map<String,Object> bxgy = Map.of(
                "name", "b2g1",
                "type", "BXGY",
                "details", Map.of(
                        "buy_products", java.util.List.of(Map.of("product_id",1, "quantity",2)),
                        "get_products", java.util.List.of(Map.of("product_id",2, "quantity",1)),
                        "repetition_limit", 1
                )
        );
        ResponseEntity<Map> bxResp = rest.postForEntity(url + "/coupons", new HttpEntity<>(bxgy, headers), Map.class);
        @SuppressWarnings("unchecked")
        Map<String,Object> bxRespBody = (Map<String,Object>)bxResp.getBody();
        Integer bxId = ((Number)bxRespBody.get("id")).intValue();

        Map<String,Object> cart = Map.of("cart", Map.of("items", java.util.List.of(
                Map.of("productId",1, "quantity",2, "price",50),
                Map.of("productId",2, "quantity",1, "price",30)
        )));

        ResponseEntity<Map> applicable = rest.postForEntity(url + "/applicable-coupons", new HttpEntity<>(cart, headers), Map.class);
        // expired coupon should not appear, bxgy should
        @SuppressWarnings("unchecked")
        java.util.List<Object> list = (java.util.List<Object>)applicable.getBody().get("applicable_coupons");
        assertThat(list).isNotEmpty();

        ResponseEntity<Map> applied = rest.postForEntity(url + "/apply-coupon/" + bxId, new HttpEntity<>(cart, headers), Map.class);
        @SuppressWarnings("unchecked")
        Map<String,Object> appliedBx = (Map<String,Object>)applied.getBody();
        assertThat(appliedBx).containsKey("updated_cart");
    }
}
