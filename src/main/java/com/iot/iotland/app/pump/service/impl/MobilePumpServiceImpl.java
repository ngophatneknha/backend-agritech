package com.iot.iotland.app.pump.service.impl;

import com.iot.iotland.app.pump.converter.MobilePumpConvert;
import com.iot.iotland.app.pump.dto.request.MobilePumpDtoRequest;
import com.iot.iotland.app.pump.service.MobilePumpService;
import com.iot.iotland.auth.security.JwtUtil;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.entity.Domain;
import com.iot.iotland.domain.service.DomainService;
import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.pump.converter.PumpConvert;
import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.pump.entity.Pump;
import com.iot.iotland.pump.mapper.PumpMapper;
import com.iot.iotland.pump.service.PumpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MobilePumpServiceImpl implements MobilePumpService {

    private final PumpService pumpService;
    private final DomainService domainService;
    private final DomainMapper domainMapper;
    private final PumpMapper pumpMapper;
    private final IoTCodeGenerator codeGenerator;
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;

    @Override
    public PageResponse<PumpDtoResponse> getPumpsByUser(
            String token,
            int page,
            int size,
            String codeIotDomain
    ) {
        // Validate token
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy username từ token
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy userId từ username
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        Integer userId = user.getUserId();

        // Lấy danh sách domain của user
        List<DomainDtoResponse> userDomains = domainService.findAllByUserId(userId);
        if (userDomains == null || userDomains.isEmpty()) {
            return PageResponse.<PumpDtoResponse>builder()
                    .content(List.of())
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(0)
                    .totalPages(0)
                    .build();
        }

        // Nếu có filter theo domain, kiểm tra domain đó thuộc user
        if (codeIotDomain != null && !codeIotDomain.isEmpty()) {
            boolean hasAccess = userDomains.stream()
                    .anyMatch(d -> d.getCodeIotDomain().equals(codeIotDomain));
            if (!hasAccess) {
                throw new AppException(ErrorCode.ACCESS_DENIED);
            }
            // Lấy pump theo domain cụ thể
            return pumpService.findAllPaged(page, size, null, codeIotDomain);
        }

        // Lấy tất cả pump của các domain của user
        // Lấy codeIotDomain của tất cả domain của user
        List<String> domainCodes = userDomains.stream()
                .map(DomainDtoResponse::getCodeIotDomain)
                .collect(Collectors.toList());

        // Lấy pump từ tất cả domain của user và gộp lại
        List<PumpDtoResponse> allPumps = domainCodes.stream()
                .flatMap(domainCode -> pumpService.findAllByDomainId(domainCode).stream())
                .collect(Collectors.toList());

        // Tính toán phân trang
        int totalElements = allPumps.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = (page - 1) * size;
        int end = Math.min(start + size, totalElements);

        List<PumpDtoResponse> pagedPumps = start < totalElements 
                ? allPumps.subList(start, end)
                : List.of();

        return PageResponse.<PumpDtoResponse>builder()
                .content(pagedPumps)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
    }

    @Override
    public PumpDtoResponse getPumpById(int pumpId) {
        // Lấy pump
        PumpDtoResponse pump = pumpService.findById(pumpId);
        
        if (pump == null) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR); // Có thể cần tạo ErrorCode.NOT_FOUND_PUMP
        }

        // Kiểm tra quyền truy cập - pump phải thuộc domain của user
        validatePumpAccess(pump.getIdDomain());

        return pump;
    }

    @Override
    public List<PumpDtoResponse> getPumpsByDomain(String token, String domainId) {
        // Validate token
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy username từ token
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy userId từ username
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        Integer userId = user.getUserId();

        // Kiểm tra domain thuộc user
        List<DomainDtoResponse> userDomains = domainService.findAllByUserId(userId);
        boolean hasAccess = userDomains.stream()
                .anyMatch(d -> d.getCodeIotDomain().equals(domainId));
        if (!hasAccess) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        // Lấy pump theo domain
        return pumpService.findAllByDomainId(domainId);
    }

    @Override
    @Transactional
    public PumpDtoResponse createOrUpdatePump(String token, MobilePumpDtoRequest mobileRequest) {
        // Validate token
        if (token == null || token.isEmpty() || !jwtUtil.isValid(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy username từ token
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null || username.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Lấy userId từ username
        var user = userAuthService.findUserByUserName(username);
        if (user == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        Integer userId = user.getUserId();

        // Kiểm tra domain thuộc user
        List<DomainDtoResponse> userDomains = domainService.findAllByUserId(userId);
        boolean hasAccess = userDomains.stream()
                .anyMatch(d -> d.getCodeIotDomain().equals(mobileRequest.getIdDomain()));
        if (!hasAccess) {
            throw new AppException(ErrorCode.ACCESS_DENIED);
        }

        // Validate domain exists
        Domain domain = domainMapper.findByCodeIotDomain(mobileRequest.getIdDomain());
        if (domain == null) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }

        // Convert từ MobilePumpDtoRequest (Instant) sang PumpDtoRequest (LocalDateTime)
        PumpDtoRequest standardRequest = MobilePumpConvert.convertMobileToStandard(mobileRequest);
        if (standardRequest == null) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // Kiểm tra nếu có idPump và pump tồn tại -> UPDATE
        if (mobileRequest.getIdPump() != null && mobileRequest.getIdPump() > 0) {
            // Kiểm tra pump có tồn tại không
            if (!pumpMapper.existsById(mobileRequest.getIdPump())) {
                throw new AppException(ErrorCode.NOT_FOUND_SENSOR); // Có thể cần tạo ErrorCode.NOT_FOUND_PUMP
            }

            // Lấy pump hiện tại để kiểm tra quyền truy cập
            Pump existingPump = pumpMapper.findById(mobileRequest.getIdPump());
            if (existingPump == null) {
                throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
            }

            // Kiểm tra quyền truy cập - pump phải thuộc domain của user
            boolean hasPumpAccess = userDomains.stream()
                    .anyMatch(d -> d.getCodeIotDomain().equals(existingPump.getIdDomain()));
            if (!hasPumpAccess) {
                throw new AppException(ErrorCode.ACCESS_DENIED);
            }

            // Convert request to entity và set idPump
            Pump pump = PumpConvert.convertDtoRequestToEntity(standardRequest);
            if (pump == null) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
            pump.setIdPump(mobileRequest.getIdPump());

            // Regenerate code when updating
            String code = codeGenerator.generatePumpCode(mobileRequest.getIdPump(), mobileRequest.getIdDomain());
            pump.setCodePump(code);
            pump.setUpdatedBy(userId);

            // Update pump
            int updated = pumpMapper.update(pump);
            if (updated == 0) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }

            // Trả về pump sau khi cập nhật
            return pumpService.findById(mobileRequest.getIdPump());
        }

        // CREATE mới - không có idPump hoặc idPump không hợp lệ
        // Convert request to entity
        Pump pump = PumpConvert.convertDtoRequestToEntity(standardRequest);
        if (pump == null) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // Set createdBy và updatedBy từ userId
        pump.setCreatedBy(userId);
        pump.setUpdatedBy(userId);

        // Insert pump
        int rows = pumpMapper.insert(pump);
        if (rows <= 0) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // Generate and update code: {iot_code_domain}$MB{pumpId}
        String code = codeGenerator.generatePumpCode(pump.getIdPump(), mobileRequest.getIdDomain());
        pumpMapper.updateCode(pump.getIdPump(), code);

        // Trả về pump sau khi tạo
        return pumpService.findById(pump.getIdPump());
    }

    @Override
    @Transactional
    public PumpDtoResponse updatePumpStatus(int pumpId, boolean isActive) {
        // Lấy pump hiện tại
        Pump pump = pumpMapper.findById(pumpId);
        if (pump == null) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR); // Có thể cần tạo ErrorCode.NOT_FOUND_PUMP
        }

        // Kiểm tra quyền truy cập
        validatePumpAccess(pump.getIdDomain());

        // Lấy userId từ SecurityContext để set updatedBy
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            var user = userAuthService.findUserByUserName(username);
            if (user != null) {
                userId = user.getUserId();
            }
        }

        // Update isActive
        pump.setIsActive(isActive);
        if (userId != null) {
            pump.setUpdatedBy(userId);
        }

        // Update pump
        int updated = pumpMapper.update(pump);
        if (updated == 0) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // Trả về pump sau khi cập nhật
        return pumpService.findById(pumpId);
    }

    /**
     * Kiểm tra quyền truy cập pump - pump phải thuộc domain của user đăng nhập
     */
    private void validatePumpAccess(String domainCode) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        if (auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            var user = userAuthService.findUserByUserName(username);
            if (user == null) {
                throw new AppException(ErrorCode.USER_NOT_FOUND);
            }

            Integer userId = user.getUserId();
            List<DomainDtoResponse> userDomains = domainService.findAllByUserId(userId);
            boolean hasAccess = userDomains.stream()
                    .anyMatch(d -> d.getCodeIotDomain().equals(domainCode));
            if (!hasAccess) {
                throw new AppException(ErrorCode.ACCESS_DENIED);
            }
        }
    }
}

