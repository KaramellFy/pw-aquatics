package com.pwaquatics.shop.catalog.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

/**
 * Crustaceans and molluscs on the list of invasive alien species of Union concern, which may not
 * be kept, transported or sold in the EU (Regulation (EU) No 1143/2014, Art. 7).
 *
 * <p>Source: Annex to Implementing Regulation (EU) 2016/1141, consolidated version of 7 August
 * 2025, with the synonyms named there and the older genus names in use in the hobby. The list is
 * changed every few years; it is a safety net for the owner's own check, not a replacement.
 */
public final class UnionListSpecies {

    /** Genus and species, lower case. */
    private static final Set<String> NAMES = Set.of(
            // Crayfish
            "cherax destructor",
            "faxonius immunis", "orconectes immunis",
            "faxonius limosus", "orconectes limosus",
            "faxonius rusticus", "orconectes rusticus",
            "faxonius virilis", "orconectes virilis",
            "pacifastacus leniusculus",
            "procambarus clarkii",
            "procambarus virginalis",
            // Crabs
            "eriocheir sinensis",
            // Snails and mussels
            "cipangopaludina chinensis", "bellamya chinensis",
            "limnoperna fortunei",
            "marisa cornuarietis",
            "mulinia lateralis");

    private UnionListSpecies() {}

    /** Whether the species is listed; authors, varieties and colour names after the name do not matter. */
    public static boolean contains(String scientificName) {
        String[] words = scientificName.strip().toLowerCase(Locale.ROOT).split("[\\s\\p{Z}]+");
        if (words.length < 2) {
            return false;
        }
        // The marbled crayfish is also written "Procambarus fallax f. virginalis".
        String species = Arrays.asList(words).contains("virginalis") ? "virginalis" : words[1];
        return NAMES.contains(words[0] + " " + species);
    }
}
