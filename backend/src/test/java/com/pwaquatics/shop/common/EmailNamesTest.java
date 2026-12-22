package com.pwaquatics.shop.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.pwaquatics.shop.common.text.EmailNames;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailNamesTest {

    @ParameterizedTest
    @ValueSource(strings = {"Anna", "Jean-Luc", "O'Neill", "Dr. Müller", "J. R.", "Søren Ægir", "李小龍"})
    void namesAreRepeated(String name) {
        assertThat(EmailNames.safe(name)).isEqualTo(name);
        assertThat(EmailNames.afterGreeting(name)).isEqualTo(" " + name);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://evil.example", "evil.example", "Win 5000", "Anna\nClick here", "a@b", "", "  ", "Call now!"})
    void anythingElseIsLeftOut(String name) {
        assertThat(EmailNames.safe(name)).isNull();
        assertThat(EmailNames.afterGreeting(name)).isEmpty();
    }
}
