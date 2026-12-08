package com.github.jinahya.epost.openapi.proxy._hidden._java.net;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@SuppressWarnings({
        "java:S101" // Class names should comply with a naming convention
})
public final class _HttpURLConnection_Utils {

    private static final int RESPONSE_CODE_200_OK = 200;

    private static final int MAX_REDIRECTS = 5;

    private static boolean isRedirect(final int responseCode) {
        return switch (responseCode) {
            case 301, 302, 303, 307, 308 -> true;
            default -> false;
        };
    }

    /**
     * {@code GET}s content of a resource located by specified URL to specified target file.
     * <p>
     * Redirects (301, 302, 303, 307, 308; relative {@code Location}s included) are followed up to
     * {@value #MAX_REDIRECTS} hops. The content is written to a temporary file next to the {@code target} and moved
     * onto the {@code target} only when completely received, so a failure never leaves a truncated {@code target}.
     *
     * @param source the URL to {@code GET}.
     * @param target the target file to which the content is saved.
     * @return the number of bytes written to the {@code target}.
     * @throws IOException if an I/O error occurs.
     */
    public static long get(final URL source, final File target) throws IOException {
        Objects.requireNonNull(source, "source is null");
        Objects.requireNonNull(target, "target is null");
        var url = source;
        for (int hops = 0; ; hops++) {
            final var connection = url.openConnection();
            try {
                connection.setDoInput(true);
                connection.setDoOutput(false);
                if (connection instanceof HttpURLConnection hurlc) {
                    hurlc.setRequestMethod("GET");
                    hurlc.setInstanceFollowRedirects(false); // handled here; across protocols too
                    hurlc.setConnectTimeout(Math.toIntExact(TimeUnit.SECONDS.toMillis(1L)));
                    hurlc.setReadTimeout(Math.toIntExact(TimeUnit.SECONDS.toMillis(2L)));
                    final var responseCode = hurlc.getResponseCode();
                    if (isRedirect(responseCode)) {
                        if (hops >= MAX_REDIRECTS) {
                            throw new IOException("too many redirects (> " + MAX_REDIRECTS + ") from " + source);
                        }
                        final var location = hurlc.getHeaderField("Location"); // equalsIgnoreCase checked
                        if (location == null) {
                            throw new IOException(responseCode + " with no Location header from " + url);
                        }
                        url = url.toURI().resolve(location).toURL(); // may be relative
                        continue;
                    }
                    if (responseCode != RESPONSE_CODE_200_OK) {
                        throw new IOException("unexpected response code: " + responseCode + " for " + url);
                    }
                }
                return copy(connection, target);
            } catch (final URISyntaxException urise) {
                throw new IOException("failed to resolve a redirect location from " + url, urise);
            } finally {
                if (connection instanceof HttpURLConnection hurlc) {
                    hurlc.disconnect();
                }
            }
        }
    }

    private static long copy(final URLConnection connection, final File target) throws IOException {
        final var directory = target.getAbsoluteFile().getParentFile().toPath();
        final var temporary = Files.createTempFile(directory, target.getName(), ".tmp");
        try {
            final long bytes;
            final long expectedBytes;
            try (var input = connection.getInputStream()) {
                expectedBytes = connection.getContentLengthLong();
                bytes = Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
            }
            if (expectedBytes >= 0 && bytes != expectedBytes) {
                throw new IOException("expected " + expectedBytes + " bytes, received " + bytes);
            }
            Files.move(temporary, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return bytes;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private _HttpURLConnection_Utils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
