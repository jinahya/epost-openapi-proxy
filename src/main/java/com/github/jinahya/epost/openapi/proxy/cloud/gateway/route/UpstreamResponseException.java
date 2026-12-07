package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.Serial;
import java.util.Optional;

/**
 * Signals that the upstream ({@code openapi.epost.go.kr}) answered with an unsuccessful {@code cmmMsgHeader} (e.g.
 * {@code successYN=N}, or {@code returnCode} other than {@code 00}).
 * <p>
 * Being a {@link ResponseStatusException}, it is rendered as {@code 502 Bad Gateway} (and as an RFC 9457
 * {@code ProblemDetail}, carrying {@code returnCode} and {@code errMsg}, when problem details are enabled) instead of an
 * opaque {@code 500}.
 */
public class UpstreamResponseException
        extends ResponseStatusException {

    @Serial
    private static final long serialVersionUID = 6512236617371016722L;

    public UpstreamResponseException(final AbstractResponseType<?> response) {
        super(HttpStatus.BAD_GATEWAY, reason(response));
        final var header = response.getCmmMsgHeader();
        returnCode = Optional.ofNullable(header).map(CmmMsgHeader::getReturnCode).orElse(null);
        errMsg = Optional.ofNullable(header).map(CmmMsgHeader::getErrMsg).orElse(null);
        getBody().setProperty("returnCode", returnCode);
        getBody().setProperty("errMsg", errMsg);
    }

    private static String reason(final AbstractResponseType<?> response) {
        final var header = response.getCmmMsgHeader();
        if (header == null) {
            return "unsuccessful upstream response: no cmmMsgHeader";
        }
        return "unsuccessful upstream response: returnCode=" + header.getReturnCode() + ", errMsg=" + header.getErrMsg();
    }

    @Getter
    private final @Nullable String returnCode;

    @Getter
    private final @Nullable String errMsg;
}
