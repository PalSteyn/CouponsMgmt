package com.monkcommerce.coupons.controller;

import com.monkcommerce.coupons.model.CartModels;
import com.monkcommerce.coupons.service.CouponEvaluationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class EvaluationController {
    private final CouponEvaluationService couponEvaluationService;

    public EvaluationController(CouponEvaluationService couponEvaluationService) {
        this.couponEvaluationService = couponEvaluationService;
    }

    @PostMapping("/applicable-coupons")
    public ResponseEntity<Map<String,Object>> applicable(@RequestBody CartModels.CartRequest cart) {
        var list = couponEvaluationService.applicableCoupons(cart);
        return ResponseEntity.ok(Map.of("applicable_coupons", list));
    }

    @PostMapping("/apply-coupon/{id}")
    public ResponseEntity<Object> apply(@PathVariable Long id, @RequestBody CartModels.CartRequest cart) {
        return ResponseEntity.ok(couponEvaluationService.applyCoupon(id, cart));
    }
}
