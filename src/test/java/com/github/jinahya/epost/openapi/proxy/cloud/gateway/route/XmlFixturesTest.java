package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.stream.XMLInputFactory;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Reads every upstream XML fixture under this package, with {@link AbstractTypeUtils#XML_MAPPER} and with
 * {@link AbstractTypeUtils#XML_DECODER}.
 */
class XmlFixturesTest {

    private static final String PACKAGE = AbstractType.class.getPackageName();

    // what the /api endpoints use
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    /**
     * Maps {@code <package>/<root element name>} to each concrete response class, by its {@code ROOT_NAME}.
     */
    private static Map<String, Class<?>> rootClasses() throws ReflectiveOperationException {
        final var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(AbstractResponseType.class));
        final var map = new HashMap<String, Class<?>>();
        for (final var bd : scanner.findCandidateComponents(PACKAGE)) {
            final var clazz = Class.forName(bd.getBeanClassName());
            if (Modifier.isAbstract(clazz.getModifiers())) {
                continue;
            }
            final java.lang.reflect.Field field;
            try {
                field = clazz.getDeclaredField("ROOT_NAME");
            } catch (final NoSuchFieldException nsfe) {
                continue; // e.g. a test-only subclass
            }
            field.setAccessible(true);
            // root names are not unique across services
            map.put(clazz.getPackageName() + "/" + field.get(null), clazz);
        }
        return map;
    }

    private static String rootName(final byte[] xml) throws Exception {
        final var factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
        final var reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
        try {
            reader.nextTag();
            return reader.getLocalName();
        } finally {
            reader.close();
        }
    }

    static Stream<Arguments> fixtures() throws Exception {
        final var roots = rootClasses();
        assertThat(roots).as("response classes, by ROOT_NAME").hasSize(18);
        final var resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:" + PACKAGE.replace('.', '/') + "/**/*.xml");
        final var arguments = Stream.<Arguments>builder();
        for (final var resource : resources) {
            final byte[] bytes;
            try (var input = resource.getInputStream()) {
                bytes = input.readAllBytes();
            }
            final var url = resource.getURL().toString();
            final var dir = url.substring(url.indexOf(PACKAGE.replace('.', '/')), url.lastIndexOf('/'));
            final var clazz = roots.get(dir.replace('/', '.') + "/" + rootName(bytes));
            if (clazz == null) {
                continue; // e.g. retrieve_deliv_area_cd_service, which has no model
            }
            arguments.add(Arguments.of(resource.getFilename(), clazz, bytes));
        }
        final var built = arguments.build().toList();
        assertThat(built).as("mapped fixtures").hasSize(31);
        return built.stream();
    }

    /**
     * Collects the non-empty {@code unknownProperties} of specified object and of every {@link AbstractType} reachable
     * from its fields (directly or in a collection).
     */
    private static Map<String, Object> unknownProperties(final AbstractType<?> object, final String path) {
        final var found = new java.util.TreeMap<String, Object>();
        if (!object.getUnknownProperties().isEmpty()) {
            found.put(path, object.getUnknownProperties());
        }
        for (Class<?> c = object.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (final var field : c.getDeclaredFields()) {
                // skip back-references (parent, requestInstance are transient) and the self-typed wrapper
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())
                        || field.getName().equals("wrapped")) {
                    continue;
                }
                field.setAccessible(true);
                final Object value;
                try {
                    value = field.get(object);
                } catch (final IllegalAccessException iae) {
                    throw new RuntimeException(iae);
                }
                if (value instanceof AbstractType<?> t) {
                    found.putAll(unknownProperties(t, path + "." + field.getName()));
                } else if (value instanceof java.util.Collection<?> collection) {
                    var i = 0;
                    for (final var e : collection) {
                        if (e instanceof AbstractType<?> t) {
                            found.putAll(unknownProperties(t, path + "." + field.getName() + "[" + i + "]"));
                        }
                        i++;
                    }
                }
            }
        }
        return found;
    }

    @DisplayName("XML_MAPPER reads every field; the result round-trips through JSON")
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("fixtures")
    void xmlMapper(final String name, final Class<?> clazz, final byte[] xml) {
        final var actual = (AbstractResponseType<?>) AbstractTypeUtils.XML_MAPPER.readValue(xml, clazz);
        assertThat(actual.getCmmMsgHeader()).isNotNull();
        // no element fell through to the catch-all, at any level
        assertThat(unknownProperties(actual, "$")).as("unknown properties").isEmpty();
        final var json = JSON_MAPPER.writeValueAsString(actual);
        assertThat(JSON_MAPPER.readValue(json, clazz)).as("JSON round-trip").isEqualTo(actual);
    }

    @DisplayName("XML_DECODER (used by exchange) reads the same as XML_MAPPER")
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("fixtures")
    void xmlDecoder(final String name, final Class<?> clazz, final byte[] xml) {
        final var expected = AbstractTypeUtils.XML_MAPPER.readValue(xml, clazz);
        final var type = ResolvableType.forClass(clazz);
        assertThat(AbstractTypeUtils.XML_DECODER.canDecode(type, MediaType.APPLICATION_XML)).isTrue();
        final var actual = AbstractTypeUtils.XML_DECODER.decodeToMono(
                Mono.just(DefaultDataBufferFactory.sharedInstance.wrap(xml)), type, MediaType.APPLICATION_XML, null
        ).block();
        assertThat(Objects.requireNonNull(actual)).isEqualTo(expected);
    }

    @DisplayName("a default XmlMapper, and Spring's default JacksonXmlDecoder, read the same as XML_MAPPER")
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("fixtures")
    void defaults(final String name, final Class<?> clazz, final byte[] xml) {
        // e.g. a downstream WebClient with default codecs; the models must not depend on XML_MAPPER's settings
        final var expected = AbstractTypeUtils.XML_MAPPER.readValue(xml, clazz);
        assertThat(new tools.jackson.dataformat.xml.XmlMapper().readValue(xml, clazz)).isEqualTo(expected);
        final var type = ResolvableType.forClass(clazz);
        final var actual = new org.springframework.http.codec.xml.JacksonXmlDecoder().decodeToMono(
                Mono.just(DefaultDataBufferFactory.sharedInstance.wrap(xml)), type, MediaType.APPLICATION_XML, null
        ).block();
        assertThat(Objects.requireNonNull(actual)).isEqualTo(expected);
    }

    @DisplayName("XML_MAPPER does not resolve external entities")
    @Test
    void xxe() {
        final var xml = """
                <?xml version="1.0"?>
                <!DOCTYPE r [<!ENTITY x SYSTEM "file:///etc/passwd">]>
                <CmmMsgHeader><errMsg>&x;</errMsg></CmmMsgHeader>
                """.getBytes();
        assertThatThrownBy(() -> AbstractTypeUtils.XML_MAPPER.readValue(xml, CmmMsgHeader.class))
                .hasMessageContaining("Undeclared general entity");
    }
}
