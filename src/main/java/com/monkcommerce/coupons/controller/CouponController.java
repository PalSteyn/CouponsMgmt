package com.monkcommerce.coupons.controller;

import com.monkcommerce.coupons.model.dto.CouponDTOs.CreateCoupon;
import com.monkcommerce.coupons.model.dto.CouponDTOs.CouponResponse;
import com.monkcommerce.coupons.service.CouponService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/coupons")
public class CouponController {
    private final CouponService service;

    public CouponController(CouponService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CouponResponse> create(@RequestBody CreateCoupon dto) throws Exception {
        var r = service.create(dto);
        return ResponseEntity.created(URI.create("/coupons/" + r.getId())).body(r);
    }

    @GetMapping
    public List<CouponResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CouponResponse> get(@PathVariable Long id) {
        return service.get(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CouponResponse> update(@PathVariable Long id, @RequestBody CreateCoupon dto) throws Exception {
        return service.update(id, dto).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.delete(id)) return ResponseEntity.noContent().build();
        return ResponseEntity.notFound().build();
    }
}
