package com.orbic.backend.discovery;

import java.util.Optional;
import java.util.regex.Pattern;

public final class JobtechListingId {

    private static final Pattern LISTING_URL = Pattern.compile(
        "^https://arbetsformedlingen\\.se/platsbanken/annonser/([0-9]+)$"
    );

    private JobtechListingId() {
    }

    public static Optional<String> fromUrl(String url) {
        if (url == null || url.isBlank()) {
            return Optional.empty();
        }

        var matcher = LISTING_URL.matcher(url.trim());

        if (!matcher.matches()) {
            return Optional.empty();
        }

        return Optional.of(matcher.group(1));
    }
}
