package com.monkcommerce.coupons.model;

import java.util.List;
import lombok.Data;

public class CartModels {
    @Data
    public static class CartRequest {
        private Cart cart;
    }

    @Data
    public static class Cart {
        private List<Item> items;
    }

    @Data
    public static class Item {
        private Long productId;
        private int quantity;
        private double price;
    }
}
