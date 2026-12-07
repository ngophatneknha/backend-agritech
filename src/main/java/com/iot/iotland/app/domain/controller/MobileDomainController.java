package com.iot.iotland.app.domain.controller;

import com.iot.iotland.app.domain.service.MobileDomainService;
import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.iot.iotland.common.utils.TokenUtils.extractToken;

@RestController
@RequestMapping(ApiPath.Mobile.BASE)
@RequiredArgsConstructor
@Tag(
        name = "Mobile Domain API",
        description = "API quản lý domain cho mobile app"
)
public class MobileDomainController {

    private final MobileDomainService mobileDomainService;

    /**
     * Lấy danh sách domain của user đăng nhập
     * GET /api/v1/app/domains
     * 
     * @param authHeader Authorization header chứa Bearer token
     * @return Danh sách domain của user
     */
    @GetMapping(ApiPath.Mobile.DOMAINS)
    public ResponseEntity<ApiResponse<List<DomainDtoResponse>>> getDomains(
            @RequestHeader("Authorization") String authHeader
    ) {
        String token = extractToken(authHeader);
        List<DomainDtoResponse> result = mobileDomainService.getDomainsByUser(token);
        
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách domain thành công"));
    }


    @PostMapping(ApiPath.Mobile.DOMAIN_CONNECTION_CHECK)
    public ResponseEntity<ApiResponse<Void>> requestConnectionCheck(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String codeIotDomain
    ) {
        mobileDomainService.requestConnectionCheck(extractToken(authHeader), codeIotDomain);
        return ResponseEntity.accepted().body(ApiResponse.success(null, "Gateway connection check started"));
    }}
