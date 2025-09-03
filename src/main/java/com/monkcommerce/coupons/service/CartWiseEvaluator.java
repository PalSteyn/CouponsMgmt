package com.monkcommerce.coupons.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.model.CartModels.CartRequest;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("CART_WISE")
public class CartWiseEvaluator implements CouponEvaluator {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Double estimateDiscount(Coupon coupon,CartRequest cartReq) {
        try {
            JsonNode details = mapper.readTree(coupon.getDetailsJson());
            double threshold = details.path("threshold").asDouble(0);
            double discountPercent = details.path("discount").asDouble(0);
            double cartTotal = cartReq.getCart().getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
            if (cartTotal > threshold) return cartTotal * discountPercent / 100.0;
        } catch (Exception ignore) {}
        return 0.0;
    }

    @Override
    public Map<String, Object> apply(Coupon coupon,CartRequest cartReq) {
        double totalPrice = cartReq.getCart().getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        double totalDiscount = estimateDiscount(coupon, cartReq);
        double finalPrice = Math.max(0, totalPrice - totalDiscount);
        Map<String,Object> out = new HashMap<>();
        out.put("updated_cart", Map.of("items", cartReq.getCart().getItems(), "total_price", totalPrice, "total_discount", totalDiscount, "final_price", finalPrice));
        return out;
    }
}
