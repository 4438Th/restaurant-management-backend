package com.hth4438.restaurant_management_backend.controller;

import com.hth4438.restaurant_management_backend.dto.base.ApiResponse;
import com.hth4438.restaurant_management_backend.dto.request.LoginRequest;
import com.hth4438.restaurant_management_backend.dto.response.AuthenticationResponse;
import com.hth4438.restaurant_management_backend.dto.response.IntrospectResponse;
import com.hth4438.restaurant_management_backend.service.AuthService;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/auth")
public class AuthController {
    AuthService authService;

    @PostMapping("/login")
    ApiResponse<AuthenticationResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.<AuthenticationResponse>builder()
                .result(authService.authenticate(request))
                .build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody String token)
            throws ParseException, JOSEException {
        return ApiResponse.<IntrospectResponse>builder()
                .result(authService.introspect(token))
                .build();
    }

    @PostMapping("/logout")
    ApiResponse<Void> logout(@RequestHeader("Authorization") String authorizationHeader)
            throws ParseException, JOSEException {
        authService.logout(authorizationHeader.substring(7));
        return ApiResponse.<Void>builder()
                .build();
    }

    @PostMapping("/refreshToken")
    ApiResponse<AuthenticationResponse> refreshToken(@RequestBody String token)
            throws ParseException, JOSEException {
        return ApiResponse.<AuthenticationResponse>builder()
                .result(authService.refreshToken(token))
                .build();
    }
}
