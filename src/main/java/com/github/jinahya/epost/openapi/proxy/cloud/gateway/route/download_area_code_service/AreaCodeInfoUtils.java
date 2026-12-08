package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service;

import com.github.jinahya.epost.openapi.proxy._hidden._java.net._HttpURLConnection_Utils;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * A utility class for extracting downloaded db files.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@Slf4j
public final class AreaCodeInfoUtils {

    static final Charset CHARSET = Charset.forName("EUC-KR");

    static final String DELIMITER = "\\|";

    // -------------------------------------------------------------------------------------------------------- download

    /**
     * Downloads specified response's {@link AreaCodeInfoResponse#getFile() file} to specified file.
     *
     * @param response the response whose {@link AreaCodeInfoResponse#getFile() file} is downloaded.
     * @param target   the target file to which {@link AreaCodeInfoResponse#getFile() response.file} is downloaded.
     * @return the number of bytes downloaded to {@code target}.
     */
    public static long downloadFile(final AreaCodeInfoResponse response, final File target)
            throws IOException {
        Objects.requireNonNull(response, "response is null");
        final var header = response.getCmmMsgHeader();
        if (header == null) {
            throw new IllegalArgumentException("response.cmmMsgHeader is null: " + response);
        }
        if (!header.isSucceeded()) {
            throw new IllegalArgumentException("response.cmmMsgHeader is not succeeded: " + header);
        }
        final var responseFile = response.getFile();
        if (responseFile == null) {
            throw new IllegalArgumentException("response.file is null");
        }
        Objects.requireNonNull(target, "target is null");
        final var url = URI.create(responseFile).toURL();
        return _HttpURLConnection_Utils.get(url, target);
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * The charset of {@code *.txt} entries; the entry <em>names</em> are in {@link #CHARSET}.
     */
    static final Charset ENTRY_CHARSET = StandardCharsets.UTF_8;

    /**
     * Returns a reader of specified entry stream. Callers must not close the reader, as the stream may be a
     * {@link ZipInputStream} positioned at an entry.
     */
    private static BufferedReader reader(final InputStream entryStream) {
        return new BufferedReader(new InputStreamReader(entryStream, ENTRY_CHARSET));
    }

    /**
     * Reads the header line, stripping the leading byte order mark (the files are UTF-8 with BOM).
     *
     * @return the header line; {@code null} if the entry is empty.
     */
    private static @Nullable String header(final BufferedReader reader) throws IOException {
        var first = reader.readLine();
        if (first != null && !first.isEmpty() && first.charAt(0) == '\uFEFF') {
            first = first.substring(1);
        }
        return (first == null || first.isEmpty()) ? null : first;
    }

    static void extract(final InputStream entryStream, final Consumer<? super String[]> headerConsumer,
                        final Consumer<? super String[]> rowConsumer)
            throws IOException {
        Objects.requireNonNull(entryStream, "entryStream is null");
        Objects.requireNonNull(headerConsumer, "headerConsumer is null");
        Objects.requireNonNull(rowConsumer, "rowConsumer is null");
        final var reader = reader(entryStream);
        final var first = header(reader);
        if (first == null) {
            return;
        }
        headerConsumer.accept(first.split(DELIMITER, -1));
        reader.lines()
                .map(l -> l.split(DELIMITER, -1))
                .forEach(rowConsumer);
    }

    private static void extract(final InputStream stream, final Consumer<? super Map<String, String>> consumer)
            throws IOException {
        assert stream != null;
        assert consumer != null;
        final var reader = reader(stream);
        final var first = header(reader);
        if (first == null) {
            return;
        }
        final var keys = first.split("\\|", -1);
        reader.lines()
                .filter(l -> !l.isEmpty())
                .map(l -> {
                    final var values = l.split("\\|", -1); // keep trailing empty columns
                    final var row = new LinkedHashMap<String, String>();
                    for (int i = 0; i < keys.length; i++) {
                        row.put(keys[i], i < values.length ? values[i] : "");
                    }
                    return row;
                })
                .forEach(consumer);
    }

    private static void extract(final InputStream stream, final String name,
                                final BiConsumer<? super String, ? super Map<String, String>> consumer)
            throws IOException {
        Objects.requireNonNull(consumer, "consumer is null");
        extract(
                stream,
                m -> consumer.accept(name, m)
        );
    }

    /**
     * Extracts specified db file stream, and accepts entry names of {@code *.txt} and rows to specified consumer.
     *
     * @param stream   the db file stream to extract.
     * @param consumer the consumer.
     * @throws IOException if an I/O error occurs.
     */
    static void extract(final InputStream stream,
                        final BiConsumer<? super String, ? super Map<String, String>> consumer)
            throws IOException {
        Objects.requireNonNull(stream, "stream is null");
        Objects.requireNonNull(consumer, "consumer is null");
        try (var zis = new ZipInputStream(stream, CHARSET)) {
            for (ZipEntry entry; (entry = zis.getNextEntry()) != null; zis.closeEntry()) {
                final var name = entry.getName();
                if (!name.endsWith(".txt")) {
                    continue;
                }
                extract(zis, name, consumer);
            }
        }
    }

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Extracts all tested entries from specified zip file to specified target directory.
     *
     * @param source    the zip file to be extracted.
     * @param target    the target directory into which the {@code source} is extracted.
     * @param predicate predicate tests each entry's name.
     * @throws IOException if an I/O error occurs.
     */
    public static void extract(final File source, final File target, final Predicate<? super String> predicate)
            throws IOException {
        if (!Objects.requireNonNull(source, "source is null").isFile()) {
            throw new IllegalArgumentException("source is not a normal file: " + source);
        }
        if (!Objects.requireNonNull(target, "target is null").isDirectory()) {
            throw new IllegalArgumentException("target is not a directory: " + target);
        }
        Objects.requireNonNull(predicate, "predicate is null");
        try (var zipFile = new ZipFile(source, CHARSET)) {
            for (var e = zipFile.entries(); e.hasMoreElements(); ) {
                final var entry = e.nextElement();
                final var file = new File(target, entry.getName());
                if (!file.toPath().normalize().startsWith(target.toPath().normalize())) {
                    throw new IOException("entry is outside of the target directory: " + entry.getName()); // zip-slip
                }
                if (entry.isDirectory()) {
                    if (!file.isDirectory() && !file.mkdirs()) {
                        throw new RuntimeException("failed to mkdir: " + file);
                    }
                    continue;
                }
                if (!predicate.test(file.getName())) {
                    log.debug("skipping {}", file);
                    continue;
                }
                Files.createDirectories(file.toPath().getParent());
                try (var input = zipFile.getInputStream(entry)) {
                    Files.copy(input, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    /**
     * Extracts all entries from specified zip file to specified target directory.
     *
     * @param source the zip file to extract.
     * @param target the target directory into which the {@code source} is extracted.
     * @throws IOException if an I/O error occurs.
     */
    public static void extract(final File source, final File target) throws IOException {
        extract(source, target, n -> true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    private AreaCodeInfoUtils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
