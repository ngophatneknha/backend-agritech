package com.iot.iotland.app.pump.service;

import com.iot.iotland.app.pump.dto.request.MobilePumpDtoRequest;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;

import java.util.List;

public interface MobilePumpService {

    /**
     * Lấy danh sách pump của user đăng nhập với phân trang
     *
     * @param token JWT access token
     * @param page Số trang (mặc định: 1)
     * @param size Số phần tử mỗi trang (mặc định: 20)
     * @param codeIotDomain Code IoT của domain (optional)
     * @return PageResponse chứa danh sách pump
     */
    PageResponse<PumpDtoResponse> getPumpsByUser(
            String token,
            int page,
            int size,
            String codeIotDomain
    );

    /**
     * Lấy thông tin chi tiết pump theo ID
     * 
     * @param pumpId ID của pump
     * @return PumpDtoResponse chứa thông tin pump
     */
    PumpDtoResponse getPumpById(int pumpId);

    /**
     * Lấy danh sách pump theo domain
     * 
     * @param token JWT access token
     * @param domainId Code IoT của domain
     * @return Danh sách pump theo domain
     */
    List<PumpDtoResponse> getPumpsByDomain(String token, String domainId);

    /**
     * Tạo mới hoặc cập nhật pump
     * - Nếu request có idPump và pump tồn tại -> cập nhật
     * - Nếu không có idPump hoặc pump không tồn tại -> tạo mới
     * 
     * @param token JWT access token
     * @param request Thông tin pump cần tạo/cập nhật (sử dụng Instant cho thời gian)
     * @return PumpDtoResponse sau khi tạo/cập nhật
     */
    PumpDtoResponse createOrUpdatePump(String token, MobilePumpDtoRequest request);

    /**
     * Cập nhật trạng thái của pump
     * 
     * @param pumpId ID của pump
     * @param isActive Trạng thái mới (true = hoạt động, false = không hoạt động)
     * @return PumpDtoResponse sau khi cập nhật
     */
    PumpDtoResponse updatePumpStatus(int pumpId, boolean isActive);
}

