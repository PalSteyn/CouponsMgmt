package com.monkcommerce.coupons.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.model.CartModels;
import com.monkcommerce.coupons.model.Coupon;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("PRODUCT_WISE")
public class ProductWiseEvaluator implements CouponEvaluator {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Double estimateDiscount(Coupon coupon, CartModels.CartRequest cart) {
        try {
            JsonNode details = mapper.readTree(coupon.getDetailsJson());
            long pid = details.path("product_id").asLong(-1);
            double discountPercent = details.path("discount").asDouble(0);
            double discount = 0;
            for (var it : cart.getCart().getItems()) {
                if (it.getProductId() != null && it.getProductId() == pid) {
                    discount += it.getPrice() * it.getQuantity() * (discountPercent / 100.0);
                }
            }
            return discount;
        } catch (Exception ignore) { }
        return 0.0;
    }

    @Override
    public Map<String, Object> apply(Coupon coupon, CartModels.CartRequest cart) {
    double totalPrice = cart.getCart().getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        double totalDiscount = estimateDiscount(coupon, cart);
        double finalPrice = Math.max(0, totalPrice - totalDiscount);
    Map<String,Object> out = new HashMap<>();
    out.put("updated_cart", Map.of("items", cart.getCart().getItems(), "total_price", totalPrice, "total_discount", totalDiscount, "final_price", finalPrice));
        return out;
    }
}
