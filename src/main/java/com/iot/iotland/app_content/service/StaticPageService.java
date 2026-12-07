package com.iot.iotland.app_content.service;

import com.iot.iotland.app_content.dto.request.StaticPageDtoRequest;
import com.iot.iotland.app_content.dto.response.StaticPageDtoResponse;

import java.util.List;

public interface StaticPageService {

    StaticPageDtoResponse create(StaticPageDtoRequest request);

    StaticPageDtoResponse update(Long id, StaticPageDtoRequest request);

    void delete(Long id);

    StaticPageDtoResponse findById(Long id);

    StaticPageDtoResponse findBySlug(String slug);

    List<StaticPageDtoResponse> findAll();
}