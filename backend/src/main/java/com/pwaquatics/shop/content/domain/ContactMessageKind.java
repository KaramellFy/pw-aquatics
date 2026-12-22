package com.pwaquatics.shop.content.domain;

/** What arrived in the shop's inbox. */
public enum ContactMessageKind {
    /** A message from the contact form. */
    MESSAGE,
    /** A withdrawal from a contract (§ 356a BGB); it has legal effect and must be handled. */
    WITHDRAWAL
}
