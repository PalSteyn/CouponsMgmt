package com.monkcommerce.coupons.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.model.CartModels.CartRequest;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("BXGY")
public class BxgyEvaluator implements CouponEvaluator {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Double estimateDiscount(Coupon coupon, CartRequest cartReq) {
        try {
            JsonNode details = mapper.readTree(coupon.getDetailsJson());
            var buyArray = details.path("buy_products");
            var getArray = details.path("get_products");
            int repetition = details.path("repetition_limit").asInt(1);

            int totalBuyMatches = 0;
            for (var b : buyArray) {
                long productId = b.path("product_id").asLong();
                int qtyRequired = b.path("quantity").asInt(0);
                int qtyInCart = cartReq.getCart().getItems().stream().filter(i -> i.getProductId() != null && i.getProductId() == productId).mapToInt(i -> i.getQuantity()).sum();
                totalBuyMatches = Math.max(totalBuyMatches, qtyInCart / Math.max(1, qtyRequired));
            }
            int timesApplicable = Math.min(totalBuyMatches, repetition);
            if (timesApplicable > 0 && getArray.size() > 0) {
                double freeValue = 0;
                for (var g : getArray) {
                    long gid = g.path("product_id").asLong();
                    int gQty = g.path("quantity").asInt(0);
                    double unitPrice = cartReq.getCart().getItems().stream().filter(i -> i.getProductId() != null && i.getProductId() == gid).mapToDouble(i -> i.getPrice()).findFirst().orElse(0.0);
                    freeValue += unitPrice * gQty * timesApplicable;
                }
                return freeValue;
            }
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
