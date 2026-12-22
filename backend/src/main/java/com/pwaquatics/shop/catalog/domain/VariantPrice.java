package com.pwaquatics.shop.catalog.domain;

import com.pwaquatics.shop.common.persistence.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A price a pack size was offered at in the shop, and for how long. The record behind every
 * "previous price" (§ 11 PAngV); it only ever gets longer.
 */
@Entity
@Table(name = "variant_prices")
public class VariantPrice extends AbstractEntity {

    @Column(name = "variant_id", nullable = false, updatable = false)
    private UUID variantId;

    /** Another pack size is another offer, so its prices are not comparable. */
    @Column(name = "pack_size", nullable = false, updatable = false)
    private int packSize;

    @Column(name = "price_cents", nullable = false, updatable = false)
    private long priceCents;

    @Column(name = "valid_from", nullable = false, updatable = false)
    private Instant validFrom;

    /** Null while the pack size is on offer at this price. */
    @Column(name = "valid_until")
    private Instant validUntil;

    protected VariantPrice() {}

    public VariantPrice(ProductVariant variant, Instant now) {
        this.variantId = variant.getId();
        this.packSize = variant.getPackSize();
        this.priceCents = variant.getPriceCents();
        this.validFrom = now;
    }

    public boolean isFor(ProductVariant variant) {
        return packSize == variant.getPackSize() && priceCents == variant.getPriceCents();
    }

    public void end(Instant now) {
        validUntil = now;
    }

    public UUID getVariantId() {
        return variantId;
    }
}
