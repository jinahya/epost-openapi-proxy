package com.github.jinahya.epost.openapi.proxy._hidden._com.springframework.web.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

import java.util.Optional;

/**
 * Utilities related to {@link UriComponents}.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@Slf4j
@SuppressWarnings({
        "java:S101" // Class names should comply with a naming convention
})
public final class _UriComponents_Utils {

    /**
     * Returns the last path segment (without any {@code ;} parameters) of specified URI.
     *
     * @param uri     the URI.
     * @param encoded {@code true} if the {@code uri} is percent-encoded, in which case the result is decoded.
     * @return an optional of the last path segment.
     */
    public static Optional<String> getFile(final String uri, final boolean encoded) {
        // build() (not build(true)), so that a not-actually-encoded uri (e.g., raw Korean) doesn't fail
        final var built = UriComponentsBuilder.fromUriString(uri).build();
        return built.getPathSegments().stream().reduce((ps1, ps2) -> ps2)
                .map(lps -> {
                    final var indexOfSemicolon = lps.indexOf(';');
                    if (indexOfSemicolon != -1) {
                        return lps.substring(0, indexOfSemicolon);
                    }
                    return lps;
                })
                .map(v -> encoded ? UriUtils.decode(v, StandardCharsets.UTF_8) : v)
                .filter(v -> !v.isBlank())
                ;
    }

    private _UriComponents_Utils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
