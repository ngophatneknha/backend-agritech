package com.iot.iotland.app_content.service.impl;

import com.iot.iotland.app_content.dto.request.StaticPageDtoRequest;
import com.iot.iotland.app_content.dto.response.StaticPageDtoResponse;
import com.iot.iotland.app_content.entity.StaticPage;
import com.iot.iotland.app_content.mapper.StaticPageMapper;
import com.iot.iotland.app_content.service.StaticPageService;
import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StaticPageServiceImpl implements StaticPageService {

    private final StaticPageMapper staticPageMapper;

    @Override
    @Transactional
    public StaticPageDtoResponse create(StaticPageDtoRequest request) {
        if (request == null) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            StaticPage page = new StaticPage();
            page.setTitle(request.getTitle());
            page.setSlug(request.getSlug());
            page.setContent(request.getContent());
            page.setStatus(request.getStatus());

            staticPageMapper.insert(page);
            return mapToResponse(page);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tạo static page", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public StaticPageDtoResponse update(Long id, StaticPageDtoRequest request) {
        if (id == null || id <= 0) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            StaticPage page = staticPageMapper.findById(id);
            if (page == null) {
                log.warn("Không tìm thấy static page với ID: {}", id);
                throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
            }

            page.setTitle(request.getTitle());
            page.setSlug(request.getSlug());
            page.setContent(request.getContent());
            page.setStatus(request.getStatus());

            staticPageMapper.update(page);
            return mapToResponse(page);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật static page ID: {}", id, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null || id <= 0) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            if (staticPageMapper.findById(id) == null) {
                log.warn("Không tìm thấy static page với ID: {}", id);
                throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
            }
            staticPageMapper.deleteById(id);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi xóa static page ID: {}", id, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StaticPageDtoResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            StaticPage page = staticPageMapper.findById(id);
            if (page == null) {
                log.warn("Không tìm thấy static page với ID: {}", id);
                throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
            }
            return mapToResponse(page);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tìm static page với ID: {}", id, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StaticPageDtoResponse findBySlug(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            StaticPage page = staticPageMapper.findBySlug(slug);
            if (page == null) {
                log.warn("Không tìm thấy static page với slug: {}", slug);
                throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
            }
            return mapToResponse(page);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi tìm static page với slug: {}", slug, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaticPageDtoResponse> findAll() {
        try {
            return staticPageMapper.findAll()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách static page", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    private StaticPageDtoResponse mapToResponse(StaticPage page) {
        return StaticPageDtoResponse.builder()
                .id(page.getId())
                .title(page.getTitle())
                .slug(page.getSlug())
                .content(page.getContent())
                .status(page.getStatus())
                .createdAt(page.getCreatedAt())
                .createdBy(page.getCreatedBy())
                .updatedAt(page.getUpdatedAt())
                .updatedBy(page.getUpdatedBy())
                .build();
    }
}