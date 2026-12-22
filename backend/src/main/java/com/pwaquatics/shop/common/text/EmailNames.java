package com.pwaquatics.shop.common.text;

import jakarta.annotation.Nullable;
import java.util.regex.Pattern;

/**
 * Names in emails to addresses nobody has proven to own yet. Anyone can type a stranger's
 * address into a form together with "a name" such as a link or an advert, and our server would
 * deliver it. Text that is not plausibly a name is therefore left out.
 */
public final class EmailNames {

    private static final int MAX_LENGTH = 60;

    /** Characters no name needs, digits (phone numbers, amounts), and dots followed by a word (web addresses). */
    private static final Pattern NOT_A_NAME =
            Pattern.compile("[\\p{Cntrl}\\p{Zl}\\p{Zp}\\p{Nd}:/\\\\@<>\\[\\]{}|=%#!?*]|\\.\\p{L}{2,}", Pattern.UNICODE_CASE);

    private EmailNames() {}

    /** The name if it is safe to repeat in an email, otherwise null. */
    public static @Nullable String safe(@Nullable String name) {
        if (name == null || name.isBlank() || name.length() > MAX_LENGTH || NOT_A_NAME.matcher(name).find()) {
            return null;
        }
        return name.strip();
    }

    /** {@code " Anna"} to follow a "Hello", or an empty string if the name is not safe to repeat. */
    public static String afterGreeting(@Nullable String name) {
        String safe = safe(name);
        return safe == null ? "" : " " + safe;
    }
}
