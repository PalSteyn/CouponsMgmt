package com.monkcommerce.coupons;

import com.monkcommerce.coupons.model.CouponType;
import com.monkcommerce.coupons.model.dto.CouponDTOs.CreateCoupon;
import com.monkcommerce.coupons.service.CouponEvaluationService;
import com.monkcommerce.coupons.service.CouponService;
import com.monkcommerce.coupons.model.CartModels;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class CouponServiceTest {
    @Autowired
    CouponService couponService;

    @Autowired
    CouponEvaluationService evalService;

    @Test
    void createAndGetCoupon() throws Exception {
    CreateCoupon c = new CreateCoupon();
    c.setName("10off");
    c.setType(CouponType.CART_WISE);
    c.setDetails(Map.of("threshold", 100, "discount", 10));
    var resp = couponService.create(c);
    assertThat(resp.getId()).isNotNull();
    var fetchedOpt = couponService.get(resp.getId());
    assertThat(fetchedOpt).isPresent();
    var fetched = fetchedOpt.get();
    assertThat(fetched.getName()).isEqualTo("10off");
    // default expiry should be approximately one week from now
    assertThat(fetched.getExpiresAt()).isNotNull();
    java.time.LocalDateTime now = java.time.LocalDateTime.now();
    java.time.LocalDateTime lower = now.plusDays(6);
    java.time.LocalDateTime upper = now.plusDays(8);
    assertThat(fetched.getExpiresAt()).isAfterOrEqualTo(lower);
    assertThat(fetched.getExpiresAt()).isBeforeOrEqualTo(upper);
    }

    @Test
    void expiredCouponNotApplicable() throws Exception {
    CreateCoupon c = new CreateCoupon();
    c.setName("expired");
    c.setType(CouponType.CART_WISE);
    c.setDetails(Map.of("threshold", 10, "discount", 50));
    c.setExpiresAt(LocalDateTime.now().minusDays(1));
    couponService.create(c);

    CartModels.CartRequest cart = new CartModels.CartRequest();
    CartModels.Cart ct = new CartModels.Cart();
    CartModels.Item it = new CartModels.Item();
    it.setProductId(1L); it.setQuantity(1); it.setPrice(20);
    ct.setItems(java.util.List.of(it));
    cart.setCart(ct);

        var applicable = evalService.applicableCoupons(cart);
        assertThat(applicable).isEmpty();
    }

    @Test
    void applyBxGyCoupon() throws Exception {
        // Create buy 2 of product 1 get 1 of product 2 free, repetition 1
    CreateCoupon c = new CreateCoupon();
    c.setName("b2g1");
    c.setType(CouponType.BXGY);
    c.setDetails(Map.of(
                "buy_products", java.util.List.of(Map.of("product_id",1, "quantity",2)),
                "get_products", java.util.List.of(Map.of("product_id",2, "quantity",1)),
                "repetition_limit", 1
        ));
        var resp = couponService.create(c);

    CartModels.CartRequest cart = new CartModels.CartRequest();
    CartModels.Cart ct = new CartModels.Cart();
    CartModels.Item it1 = new CartModels.Item(); it1.setProductId(1L); it1.setQuantity(2); it1.setPrice(50);
    CartModels.Item it2 = new CartModels.Item(); it2.setProductId(2L); it2.setQuantity(1); it2.setPrice(30);
    ct.setItems(java.util.List.of(it1, it2));
    cart.setCart(ct);

        var applicable = evalService.applicableCoupons(cart);
        assertThat(applicable).isNotEmpty();

        var applied = evalService.applyCoupon(resp.getId(), cart);
    Map<String, Object> appliedMap = (Map<String, Object>) applied;
        assertThat(appliedMap).containsKey("updated_cart");
    @SuppressWarnings("unchecked")
    Map<String,Object> updated = (Map<String,Object>)appliedMap.get("updated_cart");
        Number totalDiscount = (Number) updated.get("total_discount");
        assertThat(totalDiscount.doubleValue()).isEqualTo(30.0);
    }
}
