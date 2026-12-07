package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import com.github.jinahya.epost.openapi.proxy._hidden._com.faterxml.jackson.databind._ObjectReader_Utils;
import com.github.jinahya.epost.openapi.proxy._hidden._javax.xml.stream._XMLInputFactory_Utils;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class AbstractTypeUtils {

    // -----------------------------------------------------------------------------------------------------------------
    public static <T extends AbstractType<T>> T unmarshalNoNamespacedInstance(JAXBContext context,
                                                                              final Class<T> clazz,
                                                                              final Object source)
            throws JAXBException {
        if (context == null) {
            context = JAXBContext.newInstance(clazz);
        }
        return _XMLInputFactory_Utils.unmarshalNoNamespacedInstance(
                context,
                clazz,
                source
        );
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final Map<Class<?>, JAXBContext> CONTEXTS = new ConcurrentHashMap<>();

    private static JAXBContext context(final Class<?> clazz) {
        Objects.requireNonNull(clazz, "clazz is null");
        return CONTEXTS.computeIfAbsent(clazz, k -> {
            try {
                return JAXBContext.newInstance(k);
            } catch (final JAXBException jaxbe) {
                throw new RuntimeException("failed to create context for " + k, jaxbe);
            }
        });
    }

    public static <T extends AbstractType<T>> T unmarshalNoNamespacedInstance(final Class<T> clazz,
                                                                              final Object source)
            throws JAXBException {
        return unmarshalNoNamespacedInstance(context(clazz), clazz, source);
    }

    public static <T extends AbstractType<T>> T unmarshalNoNamespacedInstance(final Class<T> clazz,
                                                                              final String resName)
            throws IOException, JAXBException {
        try (final var resource = clazz.getResourceAsStream(resName)) {
            return unmarshalNoNamespacedInstance(clazz, resource);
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
