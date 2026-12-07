package com.iot.iotland.app_content.controller.api;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.iot.iotland.app_content.dto.request.StaticPageDtoRequest;
import com.iot.iotland.app_content.dto.response.StaticPageDtoResponse;
import com.iot.iotland.app_content.service.StaticPageService;
import com.iot.iotland.common.handlers.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/static-pages")
@RequiredArgsConstructor
public class StaticPageController {

    private final StaticPageService staticPageService;

    // GET ALL
    @GetMapping
    public ApiResponse<List<StaticPageDtoResponse>> getAll() {

        return ApiResponse.<List<StaticPageDtoResponse>>builder()
                .success(true)
                .message("Lấy danh sách static page thành công")
                .data(staticPageService.findAll())
                .build();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ApiResponse<StaticPageDtoResponse> getById(@PathVariable Long id) {

        return ApiResponse.<StaticPageDtoResponse>builder()
                .success(true)
                .message("Lấy static page thành công")
                .data(staticPageService.findById(id))
                .build();
    }

    // GET BY SLUG
    @GetMapping("/slug/{slug}")
    public ApiResponse<StaticPageDtoResponse> getBySlug(@PathVariable String slug) {

        return ApiResponse.<StaticPageDtoResponse>builder()
                .success(true)
                .message("Lấy static page theo slug thành công")
                .data(staticPageService.findBySlug(slug))
                .build();
    }

    // CREATE
    @PostMapping
    public ApiResponse<Long> create(@RequestBody @Valid StaticPageDtoRequest request) {

        StaticPageDtoResponse response = staticPageService.create(request);

        return ApiResponse.<Long>builder()
                .success(true)
                .message("Tạo static page thành công")
                .data(response.getId())
                .build();
    }

    // UPDATE
    @PutMapping("/{id}")
    public ApiResponse<Long> update(@PathVariable Long id,
                                    @RequestBody @Valid StaticPageDtoRequest request) {

        StaticPageDtoResponse response = staticPageService.update(id, request);

        return ApiResponse.<Long>builder()
                .success(true)
                .message("Cập nhật static page thành công")
                .data(response.getId())
                .build();
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {

        staticPageService.delete(id);

        return ApiResponse.builder()
                .success(true)
                .message("Xóa static page thành công")
                .build();
    }
}