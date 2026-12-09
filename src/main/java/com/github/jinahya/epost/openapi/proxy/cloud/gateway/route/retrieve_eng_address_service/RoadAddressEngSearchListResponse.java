package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;

import java.io.Serial;
import java.util.List;

@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RoadAddressEngSearchListResponse
        extends AbstractPairedResponseType<RoadAddressEngSearchListResponse, RoadAddressEngSearchListRequest> {

    @Serial
    private static final long serialVersionUID = -8470164971827744847L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "RoadAddressEngSearchListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_ROAD_ADDRESS_ENG_SEARCH_LIST = "roadAddressEngSearchList";

    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class RoadAddressEngSearchList
            extends AbstractType<RoadAddressEngSearchList> {

        @Serial
        private static final long serialVersionUID = -4962767662385926995L;

        // -------------------------------------------------------------------------------------------------------------
        @JsonIgnore
        @EqualsAndHashCode.Exclude
        @ToString.Exclude
        private transient RoadAddressEngSearchListResponse parent;

        @NotBlank
        @JsonProperty
        private String engAddress;

        @Size(min = 5, max = 5)
        @NotNull
        private String areaCode;
    }

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    /**
     * Creates a new instance.
     */
    public RoadAddressEngSearchListResponse() {
        super(RoadAddressEngSearchListRequest.class);
    }

    // ---------------------------------------------------------------------------------------------- super.cmmMsgHeader

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public RoadAddressEngSearchListResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_ROAD_ADDRESS_ENG_SEARCH_LIST)
    @JacksonXmlElementWrapper(useWrapping = false) // repeated elements, not wrapped
    private List<@Valid @NotNull RoadAddressEngSearchList> roadAddressEngSearchList;
}
