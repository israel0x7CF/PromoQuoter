package com.PromoQuoter.promo_quoter.Utils;

import com.PromoQuoter.promo_quoter.DTO.OrderDto;
import com.PromoQuoter.promo_quoter.DTO.OrderLineDto;
import com.PromoQuoter.promo_quoter.models.Order;
import com.PromoQuoter.promo_quoter.models.OrderLine;

import java.util.stream.Collectors;

public class OrderMapper {


    public static Order toEntity(OrderDto dto) {
        if (dto == null) return null;

        Order order = Order.builder()
                .id(dto.getId())
                .orderNumber(dto.getOrderNumber())
                .customerSegment(dto.getCustomerSegment())
                .totalAmount(dto.getTotalAmount())
                .finalAmount(dto.getFinalAmount())
                .orderDate(dto.getOrderDate())
                .idempotencyKey(dto.getIdempotencyKey())
                .build();

        if (dto.getItems() != null) {
            order.setItems(dto.getItems().stream()
                    .map(OrderMapper::toEntityLine)
                    .collect(Collectors.toList()));
        }

        return order;
    }

    // -----------------------------
    // OrderLineDto → OrderLine
    // -----------------------------
    private static OrderLine toEntityLine(OrderLineDto dto) {
        if (dto == null) return null;

        return OrderLine.builder()
                .id(dto.getId())
                .productId(dto.getProductId())
                .productName(dto.getProductName())
                .quantity(dto.getQuantity())
                .unitPrice(dto.getUnitPrice())
                .totalPrice(dto.getTotalPrice())
                .discountAmount(dto.getDiscountAmount())
                .finalPrice(dto.getFinalPrice())
                .build();
    }

    // -----------------------------
    // Order → OrderDto
    // -----------------------------
    public static OrderDto toDto(Order entity) {
        if (entity == null) return null;

        return OrderDto.builder()
                .id(entity.getId())
                .orderNumber(entity.getOrderNumber())
                .customerSegment(entity.getCustomerSegment())
                .totalAmount(entity.getTotalAmount())
                .finalAmount(entity.getFinalAmount())
                .orderDate(entity.getOrderDate())
                .items(entity.getItems() != null
                        ? entity.getItems().stream()
                        .map(OrderMapper::toDtoLine)
                        .collect(Collectors.toList())
                        : null)
                .idempotencyKey(entity.getIdempotencyKey())
                .build();
    }


    private static OrderLineDto toDtoLine(OrderLine entity) {
        if (entity == null) return null;

        return OrderLineDto.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .productName(entity.getProductName())
                .quantity(entity.getQuantity())
                .unitPrice(entity.getUnitPrice())
                .totalPrice(entity.getTotalPrice())
                .discountAmount(entity.getDiscountAmount())
                .finalPrice(entity.getFinalPrice())
                .build();
    }
}
