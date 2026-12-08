package com.github.jinahya.epost.openapi.proxy._hidden._java.net;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;

class HttpURLConnectionUtilsTest {

    @Test
    void preservesTheExistingFileWhenTheResponseIsTruncated(@TempDir final Path directory) throws IOException {
        final var destination = Files.writeString(directory.resolve("database.zip"), "previous download");
        final var source = URL.of(URI.create("test:/database.zip"), new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(final URL url) {
                return new URLConnection(url) {
                    @Override
                    public void connect() {
                        connected = true;
                    }

                    @Override
                    public long getContentLengthLong() {
                        return 4;
                    }

                    @Override
                    public InputStream getInputStream() {
                        return new ByteArrayInputStream(new byte[]{1, 2, 3});
                    }
                };
            }
        });

        assertThatIOException().isThrownBy(() -> _HttpURLConnection_Utils.get(source, destination.toFile()))
                .withMessage("expected 4 bytes, received 3");
        assertThat(destination).hasContent("previous download");
        try (var files = Files.list(directory)) {
            assertThat(files).containsExactly(destination);
        }
    }
}
