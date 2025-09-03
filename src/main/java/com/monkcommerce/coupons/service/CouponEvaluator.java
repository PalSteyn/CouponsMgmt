package com.monkcommerce.coupons.service;

import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.model.CartModels;

import java.util.Map;

public interface CouponEvaluator {
    /**
     * Estimate total discount value for this coupon on the given cart. Return 0 or null if not applicable.
     */
    Double estimateDiscount(Coupon coupon, CartModels.CartRequest cart);

    /**
     * Apply coupon to cart and return the updated cart map (same shape as previous implementation).
     */
    Map<String,Object> apply(Coupon coupon, CartModels.CartRequest cart);
}
