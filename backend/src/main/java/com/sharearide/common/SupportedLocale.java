package com.sharearide.common;

import java.util.Locale;

/** The six languages ShareARide ships UI, validation messages and emails in. */
public enum SupportedLocale {
    DE, EN, IT, FR, ES, PT;

    public Locale toJavaLocale() {
        return Locale.forLanguageTag(name().toLowerCase(Locale.ROOT));
    }

    public static SupportedLocale fromLanguageTagOrDefault(String tag) {
        if (tag == null || tag.isBlank()) {
            return EN;
        }
        String primary = tag.split("[-_,;]")[0].toUpperCase(Locale.ROOT);
        try {
            return SupportedLocale.valueOf(primary);
        } catch (IllegalArgumentException e) {
            return EN;
        }
    }
}
