package com.iot.iotland.app.domain.service;

import com.iot.iotland.domain.dto.response.DomainDtoResponse;

import java.util.List;

public interface MobileDomainService {
    /**
     * Lấy danh sách domain theo user_id của người đang đăng nhập
     * @param token JWT token từ Authorization header
     * @return Danh sách domain của user
     */
    List<DomainDtoResponse> getDomainsByUser(String token);

    void requestConnectionCheck(String token, String codeIotDomain);
}
