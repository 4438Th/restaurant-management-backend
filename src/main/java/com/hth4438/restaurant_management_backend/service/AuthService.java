package com.hth4438.restaurant_management_backend.service;

import com.hth4438.restaurant_management_backend.dto.base.TokenInfo;
import com.hth4438.restaurant_management_backend.dto.request.IntrospectRequest;
import com.hth4438.restaurant_management_backend.dto.request.LoginRequest;
import com.hth4438.restaurant_management_backend.dto.request.LogoutRequest;
import com.hth4438.restaurant_management_backend.dto.request.RefreshTokenRequest;
import com.hth4438.restaurant_management_backend.dto.response.AuthenticationResponse;
import com.hth4438.restaurant_management_backend.dto.response.IntrospectResponse;
import com.hth4438.restaurant_management_backend.entity.InvalidatedToken;
import com.hth4438.restaurant_management_backend.entity.User;
import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.repository.InvalidatedTokenRepository;
import com.hth4438.restaurant_management_backend.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class AuthService {
    PasswordEncoder passwordEncoder;
    UserRepository userRepository;
    InvalidatedTokenRepository invalidatedTokenRepository;
    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;
    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;
    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;


    public AuthenticationResponse authenticate(LoginRequest request) {
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!authenticated) throw new AppException(ErrorCode.UNAUTHENTICATED);
        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .token(token.getTokenValue())
                .authenticated(true)
                .expiryTime(token.getExpiryTime())
                .build();
    }

    public IntrospectResponse introspect(IntrospectRequest request) {
        var isValid = true;
        try {
            verifyToken(request.getToken(), false);
        } catch (Exception e) {
            isValid = false;
        }
        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    public void logout(LogoutRequest request) {
        try {
            var signedToken = verifyToken(request.getToken(), false);
            String jti = signedToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signedToken.getJWTClaimsSet().getExpirationTime();
            var invalidatedToken = InvalidatedToken.builder()
                    .tokenId(jti)
                    .expiryTime(expiryTime)
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);
        } catch (AppException e) {
            if (e.getErrorCode() == ErrorCode.TOKEN_EXPIRED) {
                log.warn("Token was already expired, no need to blacklist.");
                return;
            }
            throw e;
        } catch (ParseException | JOSEException e) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    public AuthenticationResponse refreshToken(RefreshTokenRequest request) {
        try {
            var signedToken = verifyToken(request.getToken(), true);
            String jti = signedToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signedToken.getJWTClaimsSet().getExpirationTime();
            var invalidatedToken = InvalidatedToken.builder()
                    .tokenId(jti)
                    .expiryTime(expiryTime)
                    .build();
            invalidatedTokenRepository.save(invalidatedToken);
            var username = signedToken.getJWTClaimsSet().getSubject();
            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
            var token = generateToken(user);
            return AuthenticationResponse.builder()
                    .token(token.getTokenValue())
                    .authenticated(true)
                    .expiryTime(token.getExpiryTime())
                    .build();
        } catch (ParseException | JOSEException e) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    private TokenInfo generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        Date issueTime = new Date();
        Date expiryTime = new Date(Instant.now().plus(VALID_DURATION, ChronoUnit.HOURS).toEpochMilli());
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer("hth4438.com")
                .issueTime(issueTime)
                .expirationTime(expiryTime)
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject object = new JWSObject(header, payload);
        try {
            object.sign(new MACSigner(SIGNER_KEY));
            String tokenValue = object.serialize();
            return TokenInfo.builder()
                    .tokenValue(tokenValue)
                    .expiryTime(expiryTime)
                    .build();
        } catch (JOSEException e) {
            log.error("Critical error: Cannot sign JWT token due to key or algorithm issue", e);
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    private SignedJWT verifyToken(String token, boolean isRefresh)
            throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        var verified = signedJWT.verify(verifier);
        if (!verified) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        Date expiryTime = (isRefresh)
                ? new Date(signedJWT.getJWTClaimsSet().getIssueTime().toInstant()
                .plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS).toEpochMilli())
                : signedJWT.getJWTClaimsSet().getExpirationTime();
        if (!expiryTime.after(new Date())) {
            if (isRefresh) {
                throw new AppException(ErrorCode.REFRESH_TOKEN_EXPIRED);
            } else {
                throw new AppException(ErrorCode.TOKEN_EXPIRED);
            }
        }
        if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        return signedJWT;
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles()))
            user.getRoles().forEach(userRole -> {
                stringJoiner.add("ROLE_" + userRole.getName());
                if (!CollectionUtils.isEmpty(userRole.getPermissions()))
                    userRole.getPermissions().forEach(userPermission ->
                            stringJoiner.add(userPermission.getName()));
            });
        return stringJoiner.toString();
    }
}
