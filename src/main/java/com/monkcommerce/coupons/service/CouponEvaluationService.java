package com.monkcommerce.coupons.service;

import com.monkcommerce.coupons.model.CartModels;
import com.monkcommerce.coupons.model.CartModels.*;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.repository.CouponRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CouponEvaluationService {
    private final CouponRepository repository;
    private final Map<String, CouponEvaluator> evaluators;

    public CouponEvaluationService(CouponRepository repository, List<CouponEvaluator> evaluatorList) {
        this.repository = repository;
        this.evaluators = evaluatorList.stream().collect(Collectors.toMap(e -> e.getClass().getAnnotation(Component.class).value(), e -> e));
    }

    public List<Map<String, Object>> applicableCoupons(CartRequest cartReq) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (cartReq == null || cartReq.getCart() == null || cartReq.getCart().getItems() == null) return out;

        for (Coupon c : repository.findAll()) {
            if (c.getExpiresAt() != null && c.getExpiresAt().isBefore(java.time.LocalDateTime.now())) continue;
            try {
                CouponEvaluator ev = evaluators.get(c.getType().name());
                if (ev == null) continue;
                Double discount = ev.estimateDiscount(c, cartReq);
                if (discount != null && discount > 0) {
                    out.add(Map.of("coupon_id", c.getId(), "type", c.getType().name().toLowerCase(), "discount", discount));
                }
            } catch (Exception ex) {
                System.out.println("Error evaluating coupon for cart: " + cartReq);
            }
        }
        return out;
    }

    public Map<String, Object> applyCoupon(Long couponId, CartModels.CartRequest cartReq) {
        try {
            var opt = repository.findById(couponId);
            if (opt.isEmpty()) return Map.of("error", "coupon_not_found");
            Coupon c = opt.get();
            if (c.getExpiresAt() != null && c.getExpiresAt().isBefore(java.time.LocalDateTime.now())) return Map.of("error", "coupon_expired");
            CouponEvaluator ev = evaluators.get(c.getType().name());
            if (ev == null) return Map.of("error", "unsupported_coupon_type");
            return ev.apply(c, cartReq);
        } catch (Exception ex) {
            return Map.of("error", "internal_error", "message", ex.getMessage());
        }
    }
}
