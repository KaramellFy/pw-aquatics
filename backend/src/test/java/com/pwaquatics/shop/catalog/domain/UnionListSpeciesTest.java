package com.pwaquatics.shop.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UnionListSpeciesTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "Procambarus clarkii", " procambarus  CLARKII ", "Procambarus clarkii 'Ghost'", "Procambarus virginalis",
        "Procambarus fallax f. virginalis", "Orconectes limosus", "Faxonius limosus", "Cherax destructor",
        "Marisa cornuarietis (Linnaeus 1758)", "Eriocheir sinensis"})
    void listedSpeciesAreRecognised(String name) {
        assertThat(UnionListSpecies.contains(name)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Neocaridina davidi", "Cambarellus patzcuarensis", "Cherax quadricarinatus", "Procambarus alleni",
        "Procambarus", "Neritina natalensis"})
    void othersAreNot(String name) {
        assertThat(UnionListSpecies.contains(name)).isFalse();
    }
}
