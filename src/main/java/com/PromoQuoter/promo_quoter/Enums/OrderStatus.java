package com.PromoQuoter.promo_quoter.Enums;

public enum OrderStatus {
    SUCCESS(200),
    CONFLICT(409),
    ERROR(500);

    private final int httpStatus;

    OrderStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}