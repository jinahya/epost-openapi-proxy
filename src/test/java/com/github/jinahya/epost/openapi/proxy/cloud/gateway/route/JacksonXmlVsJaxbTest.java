package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import jakarta.xml.bind.JAXBContext;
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
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.stream.XMLInputFactory;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that upstream XML read with Jackson ({@link AbstractTypeUtils#XML_MAPPER}) equals what JAXB, the previous
 * reader (now a test-only reference), reads from the same fixture, and that Jackson JSON round-trips the result.
 */
class JacksonXmlVsJaxbTest {

    private static final String PACKAGE = AbstractType.class.getPackageName();

    private static final tools.jackson.dataformat.xml.XmlMapper XML_MAPPER = AbstractTypeUtils.XML_MAPPER;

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

    private static AbstractType<?> jaxb(final Class<?> clazz, final byte[] xml) throws Exception {
        final var factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
        final var reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
        try {
            return (AbstractType<?>) JAXBContext.newInstance(clazz).createUnmarshaller()
                    .unmarshal(reader, clazz)
                    .getValue();
        } finally {
            reader.close();
        }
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
        final var decoder = AbstractTypeUtils.XML_DECODER;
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
