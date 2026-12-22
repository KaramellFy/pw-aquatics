package com.pwaquatics.shop.order.application;

/**
 * A withdrawal from a contract as the customer entered it.
 *
 * @param items which items the withdrawal is for; null for the whole order
 */
public record SubmitWithdrawal(String name, String email, String orderNumber, String items) {}
