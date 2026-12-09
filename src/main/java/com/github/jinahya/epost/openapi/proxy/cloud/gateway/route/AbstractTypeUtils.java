package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import com.github.jinahya.epost.openapi.proxy._hidden._com.faterxml.jackson.databind._ObjectReader_Utils;
import org.springframework.http.codec.xml.JacksonXmlDecoder;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;

import java.io.IOException;
import java.util.Objects;

public final class AbstractTypeUtils {

    // ------------------------------------------------------------------------------------------------------------ XML

    /**
     * The mapper for reading upstream XML responses; immutable and thread-safe.
     * <p>
     * Based on {@link JacksonXmlDecoder#defensiveXmlFactory()} (no DTDs, no external entities). Repeated elements are
     * read as unwrapped lists, as the upstream service sends them; namespaces are ignored.
     */
    public static final XmlMapper XML_MAPPER = XmlMapper.builder(JacksonXmlDecoder.defensiveXmlFactory())
            .defaultUseWrapper(false)
            .build();

    /**
     * A decoder of upstream XML responses, backed by {@link #XML_MAPPER}.
     */
    static final JacksonXmlDecoder XML_DECODER = new JacksonXmlDecoder(XML_MAPPER);

    /**
     * Reads an instance of specified class from specified XML source.
     *
     * @param clazz  the class of the instance.
     * @param source the source to read; e.g. an {@link java.io.InputStream} or a {@code byte[]}.
     * @param <T>    instance type parameter
     * @return an instance read from {@code source}.
     */
    public static <T extends AbstractType<T>> T readXmlInstance(final Class<T> clazz, final Object source) {
        Objects.requireNonNull(clazz, "clazz is null");
        return deserializeInstance(XML_MAPPER.readerFor(clazz), source);
    }

    public static <T extends AbstractType<T>> T readXmlInstance(final Class<T> clazz, final String resName)
            throws IOException {
        try (final var resource = clazz.getResourceAsStream(resName)) {
            return readXmlInstance(clazz, (Object) Objects.requireNonNull(resource, () -> "no resource: " + resName));
        }
    }

    // -----------------------------------------------------------------------------------------------------------------
    public static <T extends AbstractType<T>> T deserializeInstance(final ObjectReader reader, final Object source) {
        return _ObjectReader_Utils.readValue(
                reader,
                source
        );
    }

    public static <T extends AbstractType<T>> T deserializeInstance(final ObjectMapper mapper,
                                                                    final Class<T> clazz, final Object source) {
        Objects.requireNonNull(mapper, "mapper is null");
        return deserializeInstance(
                mapper.readerFor(clazz),
                source
        );
    }

    public static <T extends AbstractType<T>> T deserializeInstance(final JsonMapper.Builder builder,
                                                                    final Class<T> clazz, final Object source) {
        Objects.requireNonNull(builder, "builder is null");
        return deserializeInstance(
                builder.build(),
                clazz,
                source
        );
    }

    public static <T extends AbstractType<T>> T deserializeInstance(final Class<T> clazz, final Object source) {
        return deserializeInstance(
                JSON_MAPPER,
                clazz,
                source
        );
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final JsonMapper JSON_MAPPER = new JsonMapper(); // immutable, thread-safe (Jackson 3)

    private AbstractTypeUtils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
