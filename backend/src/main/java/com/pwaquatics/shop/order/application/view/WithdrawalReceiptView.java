package com.pwaquatics.shop.order.application.view;

import java.time.Instant;

/** @param receivedAt when the withdrawal arrived; the same time is in the acknowledgement email */
public record WithdrawalReceiptView(Instant receivedAt) {}
