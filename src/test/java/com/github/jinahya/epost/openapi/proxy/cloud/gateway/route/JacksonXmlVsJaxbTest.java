package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import jakarta.xml.bind.annotation.XmlRootElement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.http.MediaType;
import org.springframework.http.codec.xml.JacksonXmlDecoder;
import reactor.core.publisher.Mono;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.module.jakarta.xmlbind.JakartaXmlBindAnnotationModule;

import javax.xml.stream.XMLInputFactory;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Experiment: can Jackson replace JAXB for reading upstream XML, and does Jackson JSON round-trip the result?
 * <p>
 * Every {@code *.xml} fixture under this package is read with JAXB (the current path) and with Jackson XML
 * (configured to honor the {@code jakarta.xml.bind} annotations); the results must be equal and serialize to the same
 * JSON.
 */
class JacksonXmlVsJaxbTest {

    private static final String PACKAGE = AbstractType.class.getPackageName();

    // Jackson XML, honoring the JAXB annotations; repeated elements are unwrapped as in JAXB
    private static final XmlMapper XML_MAPPER = XmlMapper.builder(JacksonXmlDecoder.defensiveXmlFactory())
            .addModule(new JakartaXmlBindAnnotationModule())
            .defaultUseWrapper(false)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    // what the /api endpoints use (no JAXB module)
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private static Map<String, Class<?>> rootClasses() throws ClassNotFoundException {
        final var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(XmlRootElement.class));
        final var map = new HashMap<String, Class<?>>();
        for (final var bd : scanner.findCandidateComponents(PACKAGE)) {
            final var clazz = Class.forName(bd.getBeanClassName());
            var name = clazz.getAnnotation(XmlRootElement.class).name();
            if ("##default".equals(name)) {
                name = clazz.getSimpleName();
            }
            map.put(clazz.getPackageName() + "/" + name, clazz); // root names are not unique across services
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
                continue; // a fixture with no mapped class (e.g. an unmapped service)
            }
            arguments.add(Arguments.of(resource.getFilename(), clazz, bytes));
        }
        return arguments.build();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends AbstractType<T>> T jaxb(final Class<?> clazz, final byte[] xml) throws Exception {
        return (T) AbstractTypeUtils.unmarshalNoNamespacedInstance((Class) clazz, new ByteArrayInputStream(xml));
    }

    @DisplayName("Jackson XmlMapper reads the same as JAXB; Jackson JSON round-trips it")
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("fixtures")
    void xmlMapper(final String name, final Class<?> clazz, final byte[] xml) throws Exception {
        final AbstractType<?> expected = jaxb(clazz, xml);
        final var actual = (AbstractType<?>) XML_MAPPER.readValue(xml, clazz);
        // same object, and the same JSON the /api endpoints would emit
        assertThat(actual).as("Jackson XML vs JAXB").isEqualTo(expected);
        assertThat(JSON_MAPPER.writeValueAsString(actual)).isEqualTo(JSON_MAPPER.writeValueAsString(expected));
        // nothing fell through to the catch-all fields
        assertThat(actual.getUnknownProperties()).as("unknown properties").isEmpty();
        // JSON round-trip
        final var json = JSON_MAPPER.writeValueAsString(actual);
        assertThat(JSON_MAPPER.readValue(json, clazz)).as("JSON round-trip").isEqualTo(actual);
    }

    @DisplayName("Spring's JacksonXmlDecoder (what WebClient would use) reads the same as JAXB")
    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("fixtures")
    void springDecoder(final String name, final Class<?> clazz, final byte[] xml) throws Exception {
        final AbstractType<?> expected = jaxb(clazz, xml);
        final var decoder = new JacksonXmlDecoder(XML_MAPPER);
        final var type = ResolvableType.forClass(clazz);
        assertThat(decoder.canDecode(type, MediaType.APPLICATION_XML)).isTrue();
        final var actual = decoder.decodeToMono(
                Mono.just(DefaultDataBufferFactory.sharedInstance.wrap(xml)), type, MediaType.APPLICATION_XML, null
        ).block();
        assertThat(Objects.requireNonNull(actual)).isEqualTo(expected);
    }

    @DisplayName("Jackson XML (Spring's defensive factory) does not resolve external entities")
    @org.junit.jupiter.api.Test
    void xxe() {
        final var xml = """
                <?xml version="1.0"?>
                <!DOCTYPE r [<!ENTITY x SYSTEM "file:///etc/passwd">]>
                <CmmMsgHeader><errMsg>&x;</errMsg></CmmMsgHeader>
                """.getBytes();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> XML_MAPPER.readValue(xml, CmmMsgHeader.class))
                .hasMessageContaining("Undeclared general entity");
    }
}
