package com.monkcommerce.coupons.model.dto;

import com.monkcommerce.coupons.model.CouponType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

public class CouponDTOs {
    @Data
    public static class CreateCoupon {
        private String name;
        private CouponType type;
        private Object details; // will be serialized to JSON
        private LocalDateTime expiresAt;
    }

    @Data
    @Builder
    public static class CouponResponse {
        private Long id;
        private String name;
        private CouponType type;
        private Object details;
        private LocalDateTime expiresAt;
    }
}
