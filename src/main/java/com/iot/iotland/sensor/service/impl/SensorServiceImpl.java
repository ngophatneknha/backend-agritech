package com.iot.iotland.sensor.service.impl;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.entity.Domain;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.domain.service.DomainService;
import com.iot.iotland.landplot.entity.LandPlot;
import com.iot.iotland.landplot.mapper.LandPlotMapper;
import com.iot.iotland.landplot.service.LandPlotService;
import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.sensor.converter.SensorConvert;
import com.iot.iotland.sensor.dto.request.SensorDtoRequest;
import com.iot.iotland.sensor.dto.request.SensorThresholdDtoRequest;
import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorReferenceDetailDtoResponse;
import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;
import com.iot.iotland.sensor.entity.Sensor;
import com.iot.iotland.sensor.mapper.SensorMapper;
import com.iot.iotland.sensor.mapper.SensorReferenceDetailMapper;
import com.iot.iotland.sensor.mapper.SensorWithDetailsMapper;
import com.iot.iotland.sensor.service.SensorService;
import com.iot.iotland.sensor_history.mapper.SensorHistoryMapper;
import com.iot.iotland.user.entity.User;
import com.iot.iotland.user.mapper.UserMapper;
import com.iot.iotland.user.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SensorServiceImpl implements SensorService {

    private final SensorMapper sensorMapper;
    private final LandPlotMapper landPlotMapper;
    private final DomainMapper domainMapper;
    private final UserMapper userMapper;
    private final LandPlotService landPlotService;
    private final DomainService domainService;
    private final UserService userService;
    private final SensorReferenceDetailMapper sensorReferenceDetailMapper;
    private final SensorWithDetailsMapper sensorWithDetailsMapper;
    private final SensorHistoryMapper sensorHistoryMapper;
    private final IoTCodeGenerator codeGenerator;

    @Override
    public SensorDtoResponse getSensorById(int sensorId) {
        Sensor sensor = sensorMapper.findById(sensorId);
        return sensor != null ? SensorConvert.convertEntityToResponse(sensor) : null;
    }


    @Transactional
    @Override
    public SensorWithDetailsDtoResponse createSensor(SensorDtoRequest sensorRequestDTO) {
        validateSensorReferences(sensorRequestDTO);
        LandPlot landPlot = landPlotMapper.findByCode(sensorRequestDTO.getCodeLandPlot());
        if (landPlot == null) {
            throw new AppException(ErrorCode.NOT_FOUND_LANDPLOT);
        }

        Sensor sensor = SensorConvert.convertRequestToEntity(sensorRequestDTO);
        sensor.setDomainId(landPlot.getDomainId());
        sensor.setLandPlotId(landPlot.getLandPlotId());
        sensor.setUserId(landPlot.getUserId());

        // Tạo sensor_code trước khi insert để đảm bảo có sẵn khi trả về
        // Cần domainId để sinh code dạng DM_C<ts>_<domainId>_<seq>
        String sensorCode = codeGenerator.generateSensorCodeWithCurrentTime(sensor.getDomainId());
        sensor.setSensorCode(sensorCode);
        sensorMapper.insert(sensor);
        return SensorConvert.convertEntityToResponseDetail(sensor);
    }

    /**
     * Cập nhật thông tin một Sensor.
     *
     * @param sensorId
     * @param sensorDtoRequest Thông tin cảm biến cần cập nhật.
     * @return SensorDtoResponse sau khi cập nhật.
     */
    @Override
    public SensorWithDetailsDtoResponse updateSensor(int sensorId, SensorDtoRequest sensorDtoRequest) {
        if (!sensorMapper.existsById(sensorId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }
        validateSensorForUpdate(sensorId, sensorDtoRequest);
        Sensor existingSensor = sensorMapper.findById(sensorId);
        Sensor sensor = SensorConvert.convertRequestToEntity(sensorDtoRequest);
        sensor.setSensorId(sensorId);
        preserveThresholds(sensor, existingSensor);

        // Set updatedAt và updatedBy
        sensor.setUpdatedAt(LocalDateTime.now());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }
        if (userId != null) {
            sensor.setUpdatedBy(userId);
        }

        sensorMapper.update(sensor);
        Sensor updated = sensorMapper.findById(sensorId);
        return updated != null ? SensorConvert.convertEntityToResponseDetail(updated) : null;
    }

    @Transactional
    @Override
    public SensorWithDetailsDtoResponse updateSensorThresholds(int sensorId, SensorThresholdDtoRequest request) {
        if (!sensorMapper.existsById(sensorId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }
        validateThresholdRanges(request);

        Sensor sensor = new Sensor();
        sensor.setSensorId(sensorId);
        applyThresholdRequest(sensor, request);
        sensor.setUpdatedAt(LocalDateTime.now());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            userId = userAuth.getUserId();
        }
        if (userId != null) {
            sensor.setUpdatedBy(userId);
        }

        int updated = sensorMapper.updateThresholds(sensor);
        if (updated == 0) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        return getSensorWithDetailsById(sensorId);
    }


    @Transactional
    @Override
    public int deleteSensor(int sensorId) {
        if (!sensorMapper.existsById(sensorId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }
        sensorHistoryMapper.deleteBySensorId(sensorId);
        return sensorMapper.delete(sensorId);
    }


    @Override
    public PageResponse<SensorDtoResponse> getSensorsPaged(
            Integer sensorId, int page, int size,
            String sensorCode, String codeIotUser, String codeIotDomain,
            String codeIotLandplot, Boolean status,
            String sortOrder, String userPhone, String userName) {

        page = Math.max(page, 1);
        size = Math.max(size, 1);
        int offset = (page - 1) * size;

        List<SensorDtoResponse> sensors = sensorMapper.findAllPagedDto(
                sensorId, offset, size, sensorCode,
                codeIotLandplot, codeIotDomain, codeIotUser,
                status, sortOrder, userPhone, userName);

        long totalElements = sensorMapper.countWithFilter(
                sensorId, sensorCode, codeIotLandplot,
                codeIotDomain, codeIotUser, status,
                userPhone, userName);

        return PageResponse.<SensorDtoResponse>builder()
                .content(sensors)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages((int) Math.ceil((double) totalElements / size))
                .build();
    }

    //===== NEW METHODS FOR SENSOR WITH DETAILS =====

    @Override
    public PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPaged(
            Integer sensorId, int page, int size,
            String sensorCode, String codeIotUser, String codeIotDomain,
            String codeIotLandplot, Boolean status,
            String sortOrder, String userPhone, String userName) {

        page = Math.max(page, 1);
        size = Math.max(size, 1);
        int offset = (page - 1) * size;

        List<SensorWithDetailsDtoResponse> sensors = sensorWithDetailsMapper.findAllPagedWithDetails(
                sensorId, offset, size, sensorCode,
                codeIotLandplot, codeIotDomain, codeIotUser,
                status, sortOrder, userPhone, userName);

        long totalElements = sensorWithDetailsMapper.countWithFilter(
                sensorId, sensorCode, codeIotLandplot,
                codeIotDomain, codeIotUser, status,
                userPhone, userName);

        return PageResponse.<SensorWithDetailsDtoResponse>builder()
                .content(sensors)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages((int) Math.ceil((double) totalElements / size))
                .build();
    }

    @Override
    public SensorWithDetailsDtoResponse getSensorWithDetailsById(int sensorId) {
        return sensorWithDetailsMapper.findByIdWithDetails(sensorId);
    }

    //===== GET BY REFERENCE METHODS =====

    @Override
    public SensorReferenceDetailDtoResponse getSensorWithLandPlot(int sensorId) {
        return sensorReferenceDetailMapper.findSensorWithReferencesDetails(
                sensorId,
                false,   // includeLandPlot - cho Panel 1
                true   // includeDomain
        );
    }

    @Override
    public SensorReferenceDetailDtoResponse getSensorWithAllDetails(int sensorId) {
        return sensorReferenceDetailMapper.findSensorWithReferencesDetails(
                sensorId,
                true,   // includeLandPlot - cho Panel 1
                true    // includeDomain - cho Panel 2
        );
    }

    // ===== VALIDATION METHODS =====
    @Override
    public void validateSensorReferences(SensorDtoRequest req) {

        if (req.getCodeLandPlot() != null && !req.getCodeLandPlot().trim().isEmpty()) {
            try {
                landPlotService.findByCode(req.getCodeLandPlot());
            } catch (Exception e) {
                throw new AppException(ErrorCode.CODE_LANDPLOT_NOT_FOUND);
            }
        }

        if (req.getCodeDomain() != null && !req.getCodeDomain().trim().isEmpty()) {
            try {
                domainService.findByCodeIotDomain(req.getCodeDomain());
            } catch (Exception e) {
                throw new AppException(ErrorCode.CODE_DOMAIN_NOT_FOUND);
            }
        }

        if (req.getUserPhoneNumber() != null && !req.getUserPhoneNumber().trim().isEmpty()) {
            try {
                userService.findByPhone(Integer.parseInt(req.getUserPhoneNumber()));
            } catch (Exception e) {
                throw new AppException(ErrorCode.USER_PHONE_NOT_FOUND);
            }
        }
    }

    @Override
    public void validateSensorForUpdate(int sensorId, SensorDtoRequest request) {
        // Check sensor exists
        if (!sensorMapper.existsById(sensorId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        validateSensorReferences(request);


    }

    @Override
    public boolean existsById(int sensorId) {
        return sensorMapper.existsById(sensorId);
    }

    @Override
    public boolean existsBySensorCode(String sensorCode) {
        return sensorMapper.existsBySensorCode(sensorCode);
    }

    @Override
    public List<SensorDtoResponse> findByDomainId(int domainId) {
        return SensorConvert.convertListEntityToListResponse(sensorMapper.findByDomainId(domainId));
    }


    @Override
    public PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPagedByUsername(
            Integer sensorId, int page, int size,
            String sensorCode, String codeIotUser, String codeIotDomain,
            String codeIotLandplot, Boolean status,
            String sortOrder, String userPhone, String userName) {

        page = Math.max(page, 1);
        size = Math.max(size, 1);
        int offset = (page - 1) * size;

        List<SensorWithDetailsDtoResponse> sensors = sensorWithDetailsMapper.findAllPagedWithDetailsByUsername(
                sensorId, offset, size, sensorCode,
                codeIotLandplot, codeIotDomain, codeIotUser,
                status, sortOrder, userPhone, userName);

        long totalElements = sensorWithDetailsMapper.countWithFilterByUsername(
                sensorId, sensorCode, codeIotLandplot,
                codeIotDomain, codeIotUser, status,
                userPhone, userName);

        return PageResponse.<SensorWithDetailsDtoResponse>builder()
                .content(sensors)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages((int) Math.ceil((double) totalElements / size))
                .build();
    }


    @Override
    public List<SensorDtoResponse> getSensorStatus(String iotUser) {

        String[] parts = iotUser.split("\\$");
        int userId = Integer.parseInt(parts[2]); // US$1765944167776$14 = 14

        return SensorConvert.convertListEntityToListResponse(sensorMapper.findByUserId(userId));
    }

    @Override
    @Transactional
    public SensorWithDetailsDtoResponse updateSensorStatus(int sensorId, boolean status) {
        // Kiểm tra sensor có tồn tại không
        if (!sensorMapper.existsById(sensorId)) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        // Lấy userId từ SecurityContext
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            User userAuth = userMapper.findByUsername(username);
            if (userAuth != null) {
                userId = userAuth.getUserId();
            }
        }

        // Cập nhật status
        int updated = sensorMapper.updateStatus(sensorId, status, userId);
        if (updated == 0) {
            throw new AppException(ErrorCode.NOT_FOUND_SENSOR);
        }

        // Trả về sensor sau khi cập nhật
        return getSensorWithDetailsById(sensorId);
    }

    @Override
    public PageResponse<SensorWithDetailsDtoResponse> getSensorsWithDetailsPagedByUserId(
            Integer sensorId, int page, int size,
            String sensorCode, String codeIotUser, String codeIotDomain,
            String codeIotLandplot, Boolean status,
            String sortOrder, String userPhone, Integer userId) {

        page = Math.max(page, 1);
        size = Math.max(size, 1);
        int offset = (page - 1) * size;

        List<SensorWithDetailsDtoResponse> sensors = sensorWithDetailsMapper.findAllPagedWithDetailsByUserId(
                sensorId, offset, size, sensorCode,
                codeIotLandplot, codeIotDomain, codeIotUser,
                status, sortOrder, userPhone, userId);

        long totalElements = sensorWithDetailsMapper.countWithFilterByUserId(
                sensorId, sensorCode, codeIotLandplot,
                codeIotDomain, codeIotUser, status,
                userPhone, userId);

        return PageResponse.<SensorWithDetailsDtoResponse>builder()
                .content(sensors)
                .pageNumber(page)
                .pageSize(size)
                .totalElements(totalElements)
                .totalPages((int) Math.ceil((double) totalElements / size))
                .build();
    }

    private void preserveThresholds(Sensor target, Sensor source) {
        if (source == null) {
            return;
        }
        target.setThresholdSoilEcMax(source.getThresholdSoilEcMax());
        target.setThresholdSoilEcMin(source.getThresholdSoilEcMin());
        target.setThresholdSoilMoistureMax(source.getThresholdSoilMoistureMax());
        target.setThresholdSoilMoistureMin(source.getThresholdSoilMoistureMin());
        target.setThresholdSoilTemperatureMax(source.getThresholdSoilTemperatureMax());
        target.setThresholdSoilTemperatureMin(source.getThresholdSoilTemperatureMin());
        target.setThresholdSoilPhMax(source.getThresholdSoilPhMax());
        target.setThresholdSoilPhMin(source.getThresholdSoilPhMin());
        target.setThresholdNitoMax(source.getThresholdNitoMax());
        target.setThresholdNitoMin(source.getThresholdNitoMin());
        target.setThresholdPhotphoMax(source.getThresholdPhotphoMax());
        target.setThresholdPhotphoMin(source.getThresholdPhotphoMin());
        target.setThresholdKaliMax(source.getThresholdKaliMax());
        target.setThresholdKaliMin(source.getThresholdKaliMin());
        target.setThresholdBatteryLevelMax(source.getThresholdBatteryLevelMax());
        target.setThresholdBatteryLevelMin(source.getThresholdBatteryLevelMin());
        target.setThresholdAirTemperatureMax(source.getThresholdAirTemperatureMax());
        target.setThresholdAirTemperatureMin(source.getThresholdAirTemperatureMin());
        target.setThresholdAirHumidityMax(source.getThresholdAirHumidityMax());
        target.setThresholdAirHumidityMin(source.getThresholdAirHumidityMin());
    }

    private void applyThresholdRequest(Sensor sensor, SensorThresholdDtoRequest request) {
        if (request == null) {
            return;
        }
        sensor.setThresholdSoilEcMax(request.getThresholdSoilEcMax());
        sensor.setThresholdSoilEcMin(request.getThresholdSoilEcMin());
        sensor.setThresholdSoilMoistureMax(request.getThresholdSoilMoistureMax());
        sensor.setThresholdSoilMoistureMin(request.getThresholdSoilMoistureMin());
        sensor.setThresholdSoilTemperatureMax(request.getThresholdSoilTemperatureMax());
        sensor.setThresholdSoilTemperatureMin(request.getThresholdSoilTemperatureMin());
        sensor.setThresholdSoilPhMax(request.getThresholdSoilPhMax());
        sensor.setThresholdSoilPhMin(request.getThresholdSoilPhMin());
        sensor.setThresholdNitoMax(request.getThresholdNitoMax());
        sensor.setThresholdNitoMin(request.getThresholdNitoMin());
        sensor.setThresholdPhotphoMax(request.getThresholdPhotphoMax());
        sensor.setThresholdPhotphoMin(request.getThresholdPhotphoMin());
        sensor.setThresholdKaliMax(request.getThresholdKaliMax());
        sensor.setThresholdKaliMin(request.getThresholdKaliMin());
        sensor.setThresholdBatteryLevelMax(request.getThresholdBatteryLevelMax());
        sensor.setThresholdBatteryLevelMin(request.getThresholdBatteryLevelMin());
        sensor.setThresholdAirTemperatureMax(request.getThresholdAirTemperatureMax());
        sensor.setThresholdAirTemperatureMin(request.getThresholdAirTemperatureMin());
        sensor.setThresholdAirHumidityMax(request.getThresholdAirHumidityMax());
        sensor.setThresholdAirHumidityMin(request.getThresholdAirHumidityMin());
    }

    private void validateThresholdRanges(SensorThresholdDtoRequest request) {
        if (request == null) {
            return;
        }
        validateThresholdRange(request.getThresholdSoilEcMin(), request.getThresholdSoilEcMax());
        validateThresholdRange(request.getThresholdSoilMoistureMin(), request.getThresholdSoilMoistureMax());
        validateThresholdRange(request.getThresholdSoilTemperatureMin(), request.getThresholdSoilTemperatureMax());
        validateThresholdRange(request.getThresholdSoilPhMin(), request.getThresholdSoilPhMax());
        validateThresholdRange(request.getThresholdNitoMin(), request.getThresholdNitoMax());
        validateThresholdRange(request.getThresholdPhotphoMin(), request.getThresholdPhotphoMax());
        validateThresholdRange(request.getThresholdKaliMin(), request.getThresholdKaliMax());
        validateThresholdRange(request.getThresholdBatteryLevelMin(), request.getThresholdBatteryLevelMax());
        validateThresholdRange(request.getThresholdAirTemperatureMin(), request.getThresholdAirTemperatureMax());
        validateThresholdRange(request.getThresholdAirHumidityMin(), request.getThresholdAirHumidityMax());
    }

    private void validateThresholdRange(Double min, Double max) {
        if (min != null && max != null && min > max) {
            throw new AppException(ErrorCode.INVALID_INPUT);
        }
    }
}
