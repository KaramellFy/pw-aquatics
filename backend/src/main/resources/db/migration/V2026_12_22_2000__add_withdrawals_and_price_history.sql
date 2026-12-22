-- Withdrawals from a contract arrive in the contact inbox and are kept longer than messages
-- (docs/DATABASE.md §3.8, §6).
ALTER TABLE contact_messages
    ADD COLUMN kind varchar(20) NOT NULL DEFAULT 'MESSAGE' CHECK (kind IN ('MESSAGE', 'WITHDRAWAL'));
CREATE INDEX idx_contact_messages_retention ON contact_messages (kind, created_at);

-- Every price a pack size was offered at, the record behind "previous prices" (§ 11 PAngV).
CREATE TABLE variant_prices (
    id           uuid PRIMARY KEY,
    variant_id   uuid        NOT NULL REFERENCES product_variants (id) ON DELETE CASCADE,
    pack_size    integer     NOT NULL CHECK (pack_size > 0),
    price_cents  bigint      NOT NULL CHECK (price_cents >= 0),
    valid_from   timestamptz NOT NULL,
    valid_until  timestamptz,
    CHECK (valid_until IS NULL OR valid_until >= valid_from)
);
CREATE INDEX idx_variant_prices_variant ON variant_prices (variant_id, valid_until);
CREATE UNIQUE INDEX uq_variant_prices_current ON variant_prices (variant_id) WHERE valid_until IS NULL;

-- What is on offer today starts the record. Earlier prices were not recorded, so previous prices
-- entered before this migration stay as they are and should be checked by the owner.
INSERT INTO variant_prices (id, variant_id, pack_size, price_cents, valid_from)
SELECT gen_random_uuid(), v.id, v.pack_size, v.price_cents, now()
FROM product_variants v
JOIN products p ON p.id = v.product_id
WHERE p.status = 'ACTIVE' AND v.active;
