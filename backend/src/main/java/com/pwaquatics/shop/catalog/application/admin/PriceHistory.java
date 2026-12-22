package com.pwaquatics.shop.catalog.application.admin;

import com.pwaquatics.shop.catalog.domain.Product;
import com.pwaquatics.shop.catalog.domain.ProductStatus;
import com.pwaquatics.shop.catalog.domain.ProductVariant;
import com.pwaquatics.shop.catalog.domain.VariantPrice;
import com.pwaquatics.shop.catalog.infrastructure.VariantPriceRepository;
import com.pwaquatics.shop.common.error.BusinessRuleException;
import com.pwaquatics.shop.common.money.Money;
import jakarta.annotation.Nullable;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Keeps the prices pack sizes were offered at and checks previous prices against them. Whoever
 * advertises a reduction must state the lowest price of the 30 days before it (§ 11 PAngV,
 * Art. 6a of Directive 98/6/EC), so the struck-through price must be exactly that price. A
 * reduction that is lowered further step by step keeps the price from before the first step.
 *
 * <p>Must be used inside the transaction that changes the product.
 */
@Component
class PriceHistory {

    static final Duration PERIOD = Duration.ofDays(30);

    private final VariantPriceRepository history;
    private final Clock clock;

    PriceHistory(VariantPriceRepository history, Clock clock) {
        this.history = history;
        this.clock = clock;
    }

    /**
     * Checks the previous price of a new or changed pack size, before it is changed.
     *
     * @param variant the pack size as it is, or null for a new one
     * @throws BusinessRuleException {@code COMPARE_AT_PRICE_NOT_LOWEST}
     */
    void requireGenuineReduction(@Nullable ProductVariant variant, VariantInput input) {
        Long previous = input.compareAtPriceCents();
        if (previous == null || previous <= input.priceCents()) {
            return; // nothing advertised, or refused by the pack size itself
        }
        if (variant != null && continuesReduction(variant, input)) {
            return;
        }
        boolean samePack = variant != null && variant.getPackSize() == input.packSize();
        Money lowest = samePack ? lowest(List.of(variant.getId())).get(variant.getId()) : null;
        requireLowest(previous, lowest);
    }

    /** Checks all previous prices when a product (re)appears in the shop: a reduction ends when the offer does. */
    void requireProvenPreviousPrices(Product product) {
        Map<UUID, Money> lowest = lowestRecentPrices(product);
        for (ProductVariant variant : product.activeVariants()) {
            if (variant.getCompareAtPriceCents() != null && !isOnOffer(variant)) {
                requireLowest(variant.getCompareAtPriceCents(), lowest.get(variant.getId()));
            }
        }
    }

    /** Notes the prices the product is on offer at after a change. The change must be flushed. */
    void record(Product product) {
        Instant now = clock.instant();
        Map<UUID, VariantPrice> current = history.findCurrent(ids(product)).stream()
                .collect(Collectors.toMap(VariantPrice::getVariantId, Function.identity()));
        List<ProductVariant> onOffer =
                product.getStatus() == ProductStatus.ACTIVE ? product.activeVariants() : List.of();
        List<ProductVariant> changed = onOffer.stream()
                .filter(variant -> !current.containsKey(variant.getId()) || !current.get(variant.getId()).isFor(variant))
                .toList();
        product.getVariants().stream()
                .filter(variant -> current.containsKey(variant.getId()))
                .filter(variant -> !onOffer.contains(variant) || changed.contains(variant))
                .forEach(variant -> current.get(variant.getId()).end(now));
        history.flush(); // the old price ends before the new one starts (unique index)
        history.saveAll(changed.stream().map(variant -> new VariantPrice(variant, now)).toList());
        history.flush();
    }

    /** Per pack size, the only previous price that may be shown for a reduction made now. */
    Map<UUID, Money> lowestRecentPrices(Product product) {
        return lowest(ids(product));
    }

    private boolean continuesReduction(ProductVariant variant, VariantInput input) {
        return input.compareAtPriceCents().equals(variant.getCompareAtPriceCents())
                && input.priceCents() <= variant.getPriceCents()
                && input.packSize() == variant.getPackSize()
                && (variant.isActive() || !input.active());
    }

    private boolean isOnOffer(ProductVariant variant) {
        return !history.findCurrent(List.of(variant.getId())).isEmpty();
    }

    private Map<UUID, Money> lowest(List<UUID> variantIds) {
        return variantIds.isEmpty()
                ? Map.of()
                : history.findLowest(variantIds, clock.instant().minus(PERIOD)).stream()
                        .collect(Collectors.toMap(
                                VariantPriceRepository.LowestPrice::getVariantId,
                                price -> Money.eur(price.getPriceCents())));
    }

    private static List<UUID> ids(Product product) {
        return product.getVariants().stream().map(ProductVariant::getId).toList();
    }

    private static void requireLowest(long previousCents, @Nullable Money lowest) {
        if (lowest == null || lowest.amount() != previousCents) {
            throw new BusinessRuleException("COMPARE_AT_PRICE_NOT_LOWEST",
                    "The previous price must be the lowest price this pack size was offered at in the last 30 days.");
        }
    }
}
