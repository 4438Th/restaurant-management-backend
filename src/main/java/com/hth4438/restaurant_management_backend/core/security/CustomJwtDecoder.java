package com.hth4438.restaurant_management_backend.core.security;

import com.hth4438.restaurant_management_backend.modules.auth.repository.InvalidatedTokenRepository;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.spec.SecretKeySpec;
import java.util.Date;
import java.util.Objects;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CustomJwtDecoder implements JwtDecoder {
    InvalidatedTokenRepository invalidTokenRepository;

    @NonFinal
    @Value("${jwt.signerKey}")
    String SIGNER_KEY;
    @NonFinal
    NimbusJwtDecoder nimbusJwtDecoder;

    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            var claimsSet = signedJWT.getJWTClaimsSet();
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            boolean isRefreshRequest = false;

            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                if (request.getRequestURI().contains("/auth/refreshToken")) {
                    isRefreshRequest = true;
                }
            }
            Date expirationTime = claimsSet.getExpirationTime();
            if (!isRefreshRequest && expirationTime != null && expirationTime.before(new Date())) {
                throw new JwtException("TOKEN_ACCESS_EXPIRED");
            }

            String tokenId = claimsSet.getJWTID();
            if (invalidTokenRepository.existsById(tokenId)) {
                throw new JwtException("AUTH_ACCESS_UNAUTHENTICATED");
            }
        } catch (JwtException e) {
            throw e;
        } catch (Exception e) {
            throw new JwtException("AUTH_ACCESS_UNAUTHENTICATED");
        }
        if (Objects.isNull(nimbusJwtDecoder)) {
            SecretKeySpec secretKeySpec = new SecretKeySpec(SIGNER_KEY.getBytes(), "HS512");
            nimbusJwtDecoder = NimbusJwtDecoder
                    .withSecretKey(secretKeySpec)
                    .macAlgorithm(MacAlgorithm.HS512)
                    .build();
        }
        return nimbusJwtDecoder.decode(token);
    }
}
