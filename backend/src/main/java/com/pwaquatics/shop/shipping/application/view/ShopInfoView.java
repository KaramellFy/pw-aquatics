package com.pwaquatics.shop.shipping.application.view;

import jakarta.annotation.Nullable;
import java.time.LocalDate;

/**
 * Public, shop-wide information for every page (docs/API.md §2.3).
 *
 * @param shippingPause the live-animal shipping pause in force today, or null
 * @param operator who runs the shop, for the legal notice; null until it is configured
 */
public record ShopInfoView(@Nullable ShippingPauseNotice shippingPause, @Nullable OperatorView operator) {

    /**
     * The person or company behind the shop (§ 5 DDG).
     *
     * @param representative who represents a company
     * @param register register court and number
     */
    public record OperatorView(
            String name,
            @Nullable String representative,
            String street,
            String postalCode,
            String city,
            String countryCode,
            String email,
            String phone,
            @Nullable String register,
            @Nullable String vatId) {}

    /** @param until last day of the pause; null if it is open-ended */
    public record ShippingPauseNotice(@Nullable String message, @Nullable LocalDate until) {}
}
