package com.iot.iotland.landplot.service.Impl;

import java.util.List;

import com.iot.iotland.user.dto.response.UserResponseDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.domain.converter.DomainConvert;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.domain.entity.Domain;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.landplot.converter.LandPlotConverter;
import com.iot.iotland.landplot.dto.request.LandPlotRequestDto;
import com.iot.iotland.landplot.dto.response.LandPlotResponseDto;
import com.iot.iotland.landplot.entity.LandPlot;
import com.iot.iotland.landplot.mapper.LandPlotMapper;
import com.iot.iotland.landplot.service.LandPlotService;
import com.iot.iotland.user.entity.User;
import com.iot.iotland.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LandPlotServiceImpl implements LandPlotService {

    // LandPlot code = "LP"
    private static final String LP_PREFIX = "LP";

    private final LandPlotMapper landPlotMapper;
    private final UserMapper userMapper;
    private final DomainMapper domainMapper;
    private final IoTCodeGenerator ioTCodeGenerator;

    @Override
    @Transactional
    public PageResponse<LandPlotResponseDto> findAllPaged(int page, int size) {

        // Calculate offset
        int offset = (page - 1) * size;

        try {
            List<LandPlotResponseDto> landPlots = LandPlotConverter.toDtoList(landPlotMapper.findAllPaged(offset, size));

            long totalElements = landPlotMapper.countAll();
            int totalPages = (int) Math.ceil((double) totalElements / size);

            return PageResponse.<LandPlotResponseDto>builder()
                    .content(landPlots)
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public LandPlotResponseDto findById(Integer landPlotId) {
        try {
            LandPlot landPlot = landPlotMapper.findById(landPlotId);

            if (landPlot == null) {
                throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
            }
            return LandPlotConverter.toDto(landPlot);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public LandPlotResponseDto findByCode(String codeIotLandPlot) {
        try {
            LandPlot landPlot = landPlotMapper.findByCode(codeIotLandPlot);
            if (landPlot == null) {
                // Ưu tiên hiển thị theo code không tồn tại
                throw new AppException(ErrorCode.CODE_LANDPLOT_NOT_FOUND);
            }
            return LandPlotConverter.toDto(landPlot);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public LandPlotResponseDto findByDomainId(Integer domainId) {
        try {
            LandPlot landPlot = landPlotMapper.findByDomainId(domainId);
            if (landPlot == null) {
                throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
            }
            return LandPlotConverter.toDto(landPlot);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public LandPlotResponseDto createLandPlot(LandPlotRequestDto landPlotRequestDto) {
        LandPlot landPlot = LandPlotConverter.toEntity(landPlotRequestDto);
        // Auth user for createdBy/updatedBy
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }
        // LandPlot name already exists
        if (landPlotMapper.existsByName(landPlot.getName())) {
            throw new AppException(ErrorCode.DUPLICATE_LANDPLOT_NAME);
        }

        // Coordinates duplicated
        if (landPlotMapper.existsByCoordinates(landPlot.getLongitude(), landPlot.getLatitude())) {
            throw new AppException(ErrorCode.DUPLICATE_COORDINATES_LANDPLOT);
        }
        try {
            // Insert
            landPlotMapper.insert(landPlot);

            // Generate LandPlot Code
            String codeIotLandplot = ioTCodeGenerator.generateCodeWithCurrentTime(LP_PREFIX, landPlot.getLandPlotId());

            // Update code & updatedBy
            landPlotMapper.updateCode(landPlot.getLandPlotId(), userId, codeIotLandplot);
            landPlot.setCodeIotLandplot(codeIotLandplot);

            // Get LandPlot after have code
            LandPlot resultLandPlot = landPlotMapper.findById(landPlot.getLandPlotId());
            if (resultLandPlot == null) {
                throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
            }

            return LandPlotConverter.toDto(resultLandPlot);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.INSERT_LANDPLOT_FAILED);
        }
    }

    @Override
    @Transactional
    public LandPlotResponseDto updateLandPlot(Integer id, LandPlotRequestDto request) {
        LandPlot landPlot = landPlotMapper.findById(id);
        if (landPlot == null) {
            throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
        }

        if (request.getUserId() != null && !request.getUserId().equals(landPlot.getUserId())) {
            if (!landPlotMapper.existsUserById(request.getUserId())) {
                throw new AppException(ErrorCode.NOT_FOUND_USER);
            }
            landPlot.setUserId(request.getUserId());
        }

        // Domain has existed
        if (request.getDomainId() != null && !request.getDomainId().equals(landPlot.getDomainId())) {
            if (!landPlotMapper.existsDomainById(request.getDomainId())) {
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }
            landPlot.setDomainId(request.getDomainId());
        }

        // LandPlot name already exists
        if (request.getName() != null && !request.getName().equals(landPlot.getName())) {
            if (landPlotMapper.existsByNameAndNotId(request.getName(), id)) {
                throw new AppException(ErrorCode.DUPLICATE_LANDPLOT_NAME);
            }
            landPlot.setName(request.getName());
        }

        // Coordinates duplicated
        if (request.getLongitude() != null && request.getLatitude() != null) {
            boolean diff = !request.getLongitude().equals(landPlot.getLongitude()) || !request.getLatitude().equals(landPlot.getLatitude());
            if (diff && landPlotMapper.existsByCoordinatesAndNotId(request.getLongitude(), request.getLatitude(), id)) {
                throw new AppException(ErrorCode.DUPLICATE_COORDINATES_LANDPLOT);
            }
            if (diff) {
                landPlot.setLongitude(request.getLongitude());
                landPlot.setLatitude(request.getLatitude());
            }
        }

        // Auth user for updatedBy
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }

        if (userId != null) {
            landPlot.setUpdatedBy(userId);
        }

        try {
            landPlotMapper.update(landPlot);
            return LandPlotConverter.toDto(landPlot);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UPDATE_LANDPLOT_FAILED);
        }
    }

    @Override
    @Transactional
    public Integer deleteLandPlot(Integer landPlotId) {
        LandPlot exists = landPlotMapper.findById(landPlotId);
        if (exists == null) {
            throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
        }
        try {
            return landPlotMapper.delete(landPlotId);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.DELETE_LANDPLOT_FAILED);
        }
    }

    @Override
    @Transactional
    public Long countAll() {
        try {
            return landPlotMapper.countAll();

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public PageResponse<LandPlotResponseDto> search(
            Integer page
            , Integer size
            , String keyword
            , Integer landPlotId
            , String codeIotLandplot
            , String name
            , String soilType
            , Integer domainId
            , String codeIotDomain
            , String domainName
            , Integer userId
            , String codeIotUser
            , String userName
            , String phoneNumber
    ) {

        // Validation
        if (domainId != null && !landPlotMapper.existsDomainById(domainId)) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }

        if (userId != null && !landPlotMapper.existsUserById(userId)) {
            throw new AppException(ErrorCode.NOT_FOUND_USER);
        }

        // Calculate limit and offset
        int pageNum = (page == null || page < 1) ? 1 : page;
        int pageSize = (size == null || size < 1) ? 20 : size;
        int offset = (pageNum - 1) * pageSize;
        int limit = pageSize;

        try {
            // Search
            List<LandPlot> entities = landPlotMapper.searchLandPlots(
                    keyword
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
                    , limit
                    , offset
            );

            // Count for search
            long totalElements = landPlotMapper.countSearchLandPlots(
                    keyword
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

            int totalPages = (int) Math.ceil((double) totalElements / pageSize);

            List<LandPlotResponseDto> content = LandPlotConverter.toDtoList(entities);
            return PageResponse.<LandPlotResponseDto>builder()
                    .content(content)
                    .pageNumber(pageNum)
                    .pageSize(pageSize)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();

        } catch (Exception ex) {
            throw new AppException(ErrorCode.SEARCH_LANDPLOT_FAILED);
        }
    }

    @Override
    @Transactional
    public List<LandPlotResponseDto> findByUserId(Integer userId) {
        try {
            return LandPlotConverter.toDtoList(landPlotMapper.findAllByUserId(userId));

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    @Transactional
    public DomainDtoResponse getDomainByLandplotId(Integer landplotId) {
        try {
            LandPlot landPlot = landPlotMapper.findById(landplotId);

            if (landPlot == null) {
                throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
            }

            Domain domain = domainMapper.findById(landPlot.getDomainId());

            return DomainConvert.entityToResponse(domain);

        } catch (Exception ex) {
            throw new AppException(ErrorCode.UNEXPECTED_EXCEPTION);
        }
    }

    @Override
    public PageResponse<LandPlotResponseDto> searchByUsername(Integer page, Integer size, String keyword, Integer landPlotId, String codeIotLandplot, String name, String soilType, Integer domainId, String codeIotDomain, String domainName, Integer userId, String codeIotUser, String userName, String phoneNumber, String currentUsername) {
        // Validation
        if (domainId != null && !landPlotMapper.existsDomainById(domainId)) {
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }

        if (userId != null && !landPlotMapper.existsUserById(userId)) {
            throw new AppException(ErrorCode.NOT_FOUND_USER);
        }

        // Calculate limit and offset
        int pageNum = (page == null || page < 1) ? 1 : page;
        int pageSize = (size == null || size < 1) ? 20 : size;
        int offset = (pageNum - 1) * pageSize;
        int limit = pageSize;

        try {

            User user = userMapper.findByUsername(currentUsername);

            // Search
            List<LandPlot> entities = landPlotMapper.searchLandPlots(
                    keyword
                    , landPlotId
                    , codeIotLandplot
                    , name
                    , soilType
                    , domainId
                    , codeIotDomain
                    , domainName
                    , user.getUserId()
                    , codeIotUser
                    , userName
                    , phoneNumber
                    , limit
                    , offset
            );

            // Count for search
            long totalElements = landPlotMapper.countSearchLandPlots(
                    keyword
                    , landPlotId
                    , codeIotLandplot
                    , name
                    , soilType
                    , domainId
                    , codeIotDomain
                    , domainName
                    , user.getUserId()
                    , codeIotUser
                    , userName
                    , phoneNumber
            );

            int totalPages = (int) Math.ceil((double) totalElements / pageSize);

            List<LandPlotResponseDto> content = LandPlotConverter.toDtoList(entities);
            return PageResponse.<LandPlotResponseDto>builder()
                    .content(content)
                    .pageNumber(pageNum)
                    .pageSize(pageSize)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .build();

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new AppException(ErrorCode.SEARCH_LANDPLOT_FAILED);
        }
    }

}
