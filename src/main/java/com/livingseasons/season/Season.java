package com.livingseasons.season;

/** The four seasons in their natural progression order. */
public enum Season {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER;

    public static Season fromOrdinal(int ordinal) {
        return values()[Math.floorMod(ordinal, values().length)];
    }
}
