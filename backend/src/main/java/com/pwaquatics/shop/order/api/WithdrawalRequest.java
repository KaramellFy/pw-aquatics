package com.pwaquatics.shop.order.api;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param items which items the withdrawal is for; left out for the whole order */
public record WithdrawalRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 20) String orderNumber,
        @Nullable @Size(max = 1000) String items) {}
