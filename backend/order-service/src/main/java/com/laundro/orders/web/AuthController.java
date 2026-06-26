package com.laundro.orders.web;

import com.laundro.orders.dto.OtpChallengeRequest;
import com.laundro.orders.dto.OtpVerifyRequest;
import com.laundro.orders.dto.UserResponse;
import com.laundro.orders.service.OtpAuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final OtpAuthService otpAuthService;

    public AuthController(OtpAuthService otpAuthService) {
        this.otpAuthService = otpAuthService;
    }

    @PostMapping("/request-otp")
    public Map<String, Object> requestOtp(@Valid @RequestBody OtpChallengeRequest request) {
        String code = otpAuthService.issueChallenge(request.email(), request.displayName());
        return Map.of(
                "message", "Development OTP issued. Replace this response with email delivery in production.",
                "otp", code
        );
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<UserResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        UserResponse response = otpAuthService.verify(request.email(), request.code());
        return ResponseEntity.ok(response);
    }
}
