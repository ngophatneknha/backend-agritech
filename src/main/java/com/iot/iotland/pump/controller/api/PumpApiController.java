package com.iot.iotland.pump.controller.api;

import java.util.List;

import com.iot.iotland.common.enums.ApiPathV2;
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

import com.iot.iotland.common.handlers.ApiResponse;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.pump.service.PumpService;
import com.iot.iotland.domain.service.DomainService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(ApiPathV2.Pump.ROOT)
@RequiredArgsConstructor
public class PumpApiController {

        private final PumpService pumpService;
        private final DomainService domainService;
        private final IoTCodeGenerator codeGenerator;

        @GetMapping
        public ApiResponse<PageResponse<PumpDtoResponse>> getAll(
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(required = false) String iotCodePump,
                        @RequestParam(required = false) String iotCodeDomain,
                        Authentication authentication) {

        if (page < 1) page = 1;
        if (size <= 0) size = 10;
        if (size > 100) size = 100;

                return ApiResponse.<PageResponse<PumpDtoResponse>>builder()
                                .success(true)
                                .data(pumpService.findAllPaged(page, size, iotCodePump, iotCodeDomain))
                                .message("Lấy danh sách máy bơm thành công")
                                .build();
        }

        @GetMapping("/{id}")
        public ApiResponse<PumpDtoResponse> getById(@PathVariable Integer id) {
                return ApiResponse.<PumpDtoResponse>builder()
                                .success(true)
                                .message("Lấy máy bơm thành công")
                                .data(pumpService.findById(id))
                                .build();
        }

        @GetMapping("/newPump")
        public ApiResponse<PumpDtoResponse> getNewPump() {
                return ApiResponse.<PumpDtoResponse>builder()
                                .success(true)
                                .message("Lấy máy bơm mới nhất thành công")
                                .data(pumpService.findNewPump())
                                .build();
        }

        @GetMapping("/code/{code}")
        public ApiResponse<PumpDtoResponse> getByCode(@PathVariable String code) {
                var data = pumpService.findByCodePump(code);
                if (data == null) {
                        return ApiResponse.<PumpDtoResponse>builder()
                                        .success(false)
                                        .message("Không tìm thấy máy bơm")
                                        .build();
                }
                return ApiResponse.<PumpDtoResponse>builder()
                                .success(true)
                                .message("Lấy máy bơm theo code thành công")
                                .data(data)
                                .build();
        }

        @GetMapping("/domain/{domainId}")
        public ApiResponse<List<PumpDtoResponse>> getPumpsByDomain(@PathVariable String domainId) {
                return ApiResponse.<List<PumpDtoResponse>>builder()
                                .success(true)
                                .message("Lấy danh sách máy bơm theo domain thành công")
                                .data(pumpService.findAllByDomainId(domainId))
                                .build();
        }

        @PostMapping
        public ApiResponse<Integer> create(@RequestBody @Valid PumpDtoRequest request) {
                // Validate domain exists
                if (!domainService.existsByCodeIotDomain(request.getIdDomain())) {
                        return ApiResponse.<Integer>builder()
                                        .success(false)
                                        .message("Domain không tồn tại")
                                        .build();
                }

                return ApiResponse.<Integer>builder()
                                .success(true)
                                .message("Tạo máy bơm thành công")
                                .data(pumpService.insertPump(request))
                                .build();
        }

        @PutMapping("/{id}")
        public ApiResponse<Integer> update(@PathVariable Integer id,
                        @RequestBody @Valid PumpDtoRequest request) {
                // Validate domain exists
                if (!domainService.existsByCodeIotDomain(request.getIdDomain())) {
                        return ApiResponse.<Integer>builder()
                                        .success(false)
                                        .message("Domain không tồn tại")
                                        .build();
                }

                return ApiResponse.<Integer>builder()
                                .success(true)
                                .message("Cập nhật máy bơm thành công")
                                .data(pumpService.updatePump(id, request))
                                .build();
        }

        @DeleteMapping("/{id}")
        public ApiResponse<Object> delete(@PathVariable Integer id) {
                pumpService.deletePump(id);
                return ApiResponse.builder()
                                .success(true)
                                .message("Xóa máy bơm thành công")
                                .build();
        }
}
