package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_longitudinal_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.UriBuilder;

import java.io.Serial;
import java.util.function.BiConsumer;

@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LongitudinalDomesticListRequest
        extends AbstractPairedRequestType<LongitudinalDomesticListRequest, LongitudinalDomesticListResponse> {

    @Serial
    private static final long serialVersionUID = -5844123251942291873L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static LongitudinalDomesticListRequest of(@Nullable final String serviceKey, final String rgist) {
        final var instance = of(LongitudinalDomesticListRequest::new, serviceKey);
        instance.setRgist(rgist);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super LongitudinalDomesticListRequest, ? super UriBuilder> URI_BUILDER =
            (s, b) -> {
                b.path(_RetrieveLongitudinalServiceConstants.REQUEST_URI_GET_LONGITUDINAL_DOMESTIC_LIST)
                        .queryParam(_RetrieveLongitudinalServiceConstants.PARAM_RGIST, s.getRgist());
            };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    /**
     * Creates a new instance.
     */
    public LongitudinalDomesticListRequest() {
        super(LongitudinalDomesticListResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @Pattern(regexp = "\\d{13}")
    @NotBlank
    private String rgist; // 등기번호
}
