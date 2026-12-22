package com.pwaquatics.shop.catalog.application.admin.view;

import com.pwaquatics.shop.common.money.Money;
import jakarta.annotation.Nullable;
import java.util.UUID;

/**
 * A pack size as edited in the admin area.
 *
 * @param lowestRecentPrice the lowest price it was offered at in the last 30 days, the only
 *     previous price a new reduction may show; null if it was not on offer
 */
public record AdminVariantView(
        UUID id,
        String sku,
        String name,
        @Nullable String nameDe,
        int packSize,
        Money price,
        @Nullable Money compareAtPrice,
        @Nullable Money lowestRecentPrice,
        boolean active,
        int sortOrder) {}
