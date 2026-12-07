package com.iot.iotland.app.login.controller;

import com.iot.iotland.app.login.service.MobileAuthService;
import com.iot.iotland.auth.dto.request.LoginRequestDto;
import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.utils.TokenUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.iot.iotland.common.utils.TokenUtils.extractToken;

@RestController
@RequestMapping(ApiPath.Mobile.BASE)
@RequiredArgsConstructor
@Tag(
        name = "Mobile Authentication API",
        description = "Các API xử lý xác thực, đăng nhập, refresh token cho mobile app"
)
public class MobileAuthController {

    private final MobileAuthService mobileAuthService;

    /**
     * Mobile Login API
     * POST /api/v1/app/auth/login
     */
    @PostMapping(ApiPath.Mobile.LOGIN)
    public ResponseEntity<?> login(@RequestBody LoginRequestDto req) {
        return mobileAuthService.login(req);
    }

    /**
     * Mobile Logout API
     * POST /api/v1/app/auth/logout
     */
    @PostMapping(ApiPath.Mobile.LOGOUT)
    public ResponseEntity<?> logout() {
        return mobileAuthService.logout();
    }

    /**
     * Mobile Refresh Token API
     * POST /api/v1/app/auth/refresh
     */
    @PostMapping(ApiPath.Mobile.REFRESH)
    public ResponseEntity<?> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Ưu tiên lấy từ header (mobile thường dùng header hơn cookie)
        String token = refreshToken;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = extractToken(authHeader);
        }
        return mobileAuthService.refresh(token);
    }

    /**
     * Get User Info API
     * GET /api/v1/app/auth/info
     */
    @GetMapping(ApiPath.Mobile.INFO)
    public ResponseEntity<?> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = extractToken(authHeader);
        }
        return mobileAuthService.getUserInfo(token);
    }

    /**
     * Soft Delete Account API (Xóa mềm tài khoản) - Chỉ dành cho Admin
     * DELETE /api/v1/app/auth/delete-account/{userId}
     */
    @DeleteMapping(ApiPath.Mobile.DELETE_ACCOUNT)
    public ResponseEntity<?> softDeleteAccount(
            @PathVariable("userId") Integer userId,
            @RequestHeader("Authorization") String authHeader) {
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = extractToken(authHeader);
        }
        return mobileAuthService.softDeleteAccount(userId, token);
    }
}

