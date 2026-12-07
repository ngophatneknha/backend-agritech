package com.iot.iotland.landplot.controller.api;

import com.iot.iotland.user.dto.response.UserResponseDto;
import com.iot.iotland.user.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iot.iotland.common.enums.ApiPath;
import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.service.DomainService;
import com.iot.iotland.landplot.dto.request.LandPlotRequestDto;
import com.iot.iotland.landplot.dto.response.LandPlotResponseDto;
import com.iot.iotland.landplot.service.LandPlotService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping(ApiPath.LandPlot.ROOT)
@RequiredArgsConstructor
public class LandPlotApiController {

    private final LandPlotService landPlotService;
    private final DomainService domainService;

    @GetMapping
    public ApiResponse<PageResponse<LandPlotResponseDto>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.<PageResponse<LandPlotResponseDto>>builder()
                .success(true)
                .data(landPlotService.findAllPaged(page, size))
                .message("Lấy danh sách Landplot thành công")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<LandPlotResponseDto> getById(@PathVariable Integer id) {
        return ApiResponse.<LandPlotResponseDto>builder()
                .success(true)
                .message("Lấy Landplot thành công")
                .data(landPlotService.findById(id))
                .build();
    }

    @PostMapping("/{codeIotDomain}")
    public ApiResponse<LandPlotResponseDto> create(
            @PathVariable String codeIotDomain,
            @RequestBody @Valid LandPlotRequestDto request) {
        DomainDtoResponse domain = domainService.findByCodeIotDomain(codeIotDomain);
        if (domain == null) {
            return ApiResponse.<LandPlotResponseDto>builder()
                    .success(false)
                    .message("Domain không tồn tại")
                    .build();
        }

        request.setUserId(domain.getUserId());
        request.setDomainId(domain.getDomainId());

        return ApiResponse.<LandPlotResponseDto>builder()
                .success(true)
                .message("Tạo Landplot thành công")
                .data(landPlotService.createLandPlot(request))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<LandPlotResponseDto> update(
            @PathVariable Integer id,
            @RequestBody @Valid LandPlotRequestDto request
    ) {
        DomainDtoResponse domain = domainService.findById(request.getDomainId());

        if (domain == null) {
            return ApiResponse.<LandPlotResponseDto>builder()
                    .success(false)
                    .message("Domain không tồn tại")
                    .build();
        }

        return ApiResponse.<LandPlotResponseDto>builder()
                .success(true)
                .message("Cập nhật Landplot thành công")
                .data(landPlotService.updateLandPlot(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Integer id) {

        landPlotService.deleteLandPlot(id);

        return ApiResponse.builder()
                .success(true)
                .message("Xóa Landplot thành công")
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<PageResponse<LandPlotResponseDto>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer landPlotId,
            @RequestParam(required = false) String codeIotLandplot,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String soilType,
            @RequestParam(required = false) Integer domainId,
            @RequestParam(required = false) String codeIotDomain,
            @RequestParam(required = false) String domainName,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String codeIotUser,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            Authentication authentication
    ) {

        String currentUsername = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {

            PageResponse<LandPlotResponseDto> dataByUsername = landPlotService.searchByUsername(
                    page
                    , size
                    , keyword
                    , landPlotId
                    , codeIotLandplot
                    , name
                    , soilType
                    , domainId
                    , codeIotDomain
                    , domainName
                    , userId
                    , codeIotUser
                    , userName
                    , phoneNumber
                    , currentUsername
            );

            return ApiResponse.<PageResponse<LandPlotResponseDto>>builder()
                    .success(true)
                    .data(dataByUsername)
                    .message("Lấy danh sách Landplot theo cá nhân thành công")
                    .build();
        }

        PageResponse<LandPlotResponseDto> data = landPlotService.search(
                page
                , size
                , keyword
                , landPlotId
                , codeIotLandplot
                , name
                , soilType
                , domainId
                , codeIotDomain
                , domainName
                , userId
                , codeIotUser
                , userName
                , phoneNumber
        );

        return ApiResponse.<PageResponse<LandPlotResponseDto>>builder()
                .success(true)
                .message("Tìm kiếm LandPlot thành công")
                .data(data)
                .build();
    }

    @GetMapping("/get-domain/{landPlotId}")
    public ApiResponse<Object> getDomainByLandPlotId(@PathVariable Integer landPlotId) {
        return ApiResponse.<Object>builder()
                .success(true)
                .message("Lấy Domain của LandPlot thành công")
                .data(landPlotService.getDomainByLandplotId(landPlotId))
                .build();
    }

    @GetMapping("/by-code/{code}")
    public ApiResponse<LandPlotResponseDto> getByCode(@PathVariable String code) {
        return ApiResponse.<LandPlotResponseDto>builder()
                .success(true).message("Lấy LandPlot theo code thành công")
                .data(landPlotService.findByCode(code)).build();
    }
}
