package com.pwaquatics.shop.catalog.infrastructure;

import com.pwaquatics.shop.catalog.domain.VariantPrice;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VariantPriceRepository extends JpaRepository<VariantPrice, UUID> {

    /** The prices these pack sizes are on offer at right now. */
    @Query("SELECT p FROM VariantPrice p WHERE p.variantId IN :variantIds AND p.validUntil IS NULL")
    List<VariantPrice> findCurrent(@Param("variantIds") Collection<UUID> variantIds);

    /** A pack size and the lowest price it was offered at. */
    interface LowestPrice {
        UUID getVariantId();

        long getPriceCents();
    }

    /** Per pack size, the lowest price it was offered at since {@code since}, for its present size. */
    @Query("""
            SELECT p.variantId AS variantId, min(p.priceCents) AS priceCents
            FROM VariantPrice p JOIN ProductVariant v ON v.id = p.variantId AND v.packSize = p.packSize
            WHERE p.variantId IN :variantIds AND (p.validUntil IS NULL OR p.validUntil > :since)
            GROUP BY p.variantId
            """)
    List<LowestPrice> findLowest(@Param("variantIds") Collection<UUID> variantIds, @Param("since") Instant since);
}
