package com.monkcommerce.coupons.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.model.dto.CouponDTOs.CreateCoupon;
import com.monkcommerce.coupons.model.dto.CouponDTOs.CouponResponse;
import com.monkcommerce.coupons.repository.CouponRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CouponService {
    private final CouponRepository repository;
    private final ObjectMapper mapper = new ObjectMapper();

    public CouponService(CouponRepository repository) {
        this.repository = repository;
    }

    public CouponResponse create(CreateCoupon dto) throws Exception {
    String detailsJson = mapper.writeValueAsString(dto.getDetails() == null ? new Object() : dto.getDetails());
    java.time.LocalDateTime expires = dto.getExpiresAt() == null ? java.time.LocalDateTime.now().plusWeeks(1) : dto.getExpiresAt();
    Coupon c = Coupon.builder()
        .name(dto.getName())
        .type(dto.getType())
        .detailsJson(detailsJson)
        .expiresAt(expires)
        .build();
    c = repository.save(c);
        return toResponse(c);
    }

    public List<CouponResponse> list() {
        return repository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public Optional<CouponResponse> get(Long id) {
        return repository.findById(id).map(this::toResponse);
    }

    public Optional<CouponResponse> update(Long id, CreateCoupon dto) throws Exception {
        return repository.findById(id).map(c -> {
            try {
        String detailsJson = mapper.writeValueAsString(dto.getDetails() == null ? new Object() : dto.getDetails());
        Coupon updated = Coupon.builder()
            .id(c.getId())
            .name(dto.getName() != null ? dto.getName() : c.getName())
            .type(dto.getType() != null ? dto.getType() : c.getType())
            .detailsJson(detailsJson != null ? detailsJson : c.getDetailsJson())
            .createdAt(c.getCreatedAt())
            .expiresAt(dto.getExpiresAt() != null ? dto.getExpiresAt() : c.getExpiresAt())
            .build();
        return toResponse(repository.save(updated));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public boolean delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    private CouponResponse toResponse(Coupon c) {
        Object details;
        try { details = mapper.readValue(c.getDetailsJson(), Object.class); } catch (Exception ex) { details = null; }
        return CouponResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .type(c.getType())
                .details(details)
                .expiresAt(c.getExpiresAt())
                .build();
    }
}
