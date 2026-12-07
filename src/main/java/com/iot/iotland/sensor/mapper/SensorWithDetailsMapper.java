package com.iot.iotland.sensor.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.iot.iotland.sensor.dto.response.SensorWithDetailsDtoResponse;

@Mapper
public interface SensorWithDetailsMapper {

    /**
     * Lấy danh sách Sensor với thông tin chi tiết theo phân trang
     */
    List<SensorWithDetailsDtoResponse> findAllPagedWithDetails(
            @Param("sensorId") Integer sensorId,         // đổi int -> Integer
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("sortOrder") String sortOrder,
            @Param("userPhone") String userPhone,
            @Param("userName") String userName
    );

    /**
     * Lấy thông tin một Sensor với chi tiết theo ID
     */
    SensorWithDetailsDtoResponse findByIdWithDetails(@Param("sensorId") int sensorId);

    /**
     * Đếm số lượng Sensor với filter
     */
    int countWithFilter(
            @Param("sensorId") Integer sensorId,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("userPhone") String userPhone,
            @Param("userName") String userName
    );

    List<SensorWithDetailsDtoResponse> findAllPagedWithDetailsByUsername(
            @Param("sensorId") Integer sensorId,         // đổi int -> Integer
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("sortOrder") String sortOrder,
            @Param("userPhone") String userPhone,
            @Param("userName") String userName
    );

    int countWithFilterByUsername(
            @Param("sensorId") Integer sensorId,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("userPhone") String userPhone,
            @Param("userName") String userName
    );

    List<SensorWithDetailsDtoResponse> findAllPagedWithDetailsByUserId(
            @Param("sensorId") Integer sensorId,
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("sortOrder") String sortOrder,
            @Param("userPhone") String userPhone,
            @Param("userId") Integer userId
    );

    int countWithFilterByUserId(
            @Param("sensorId") Integer sensorId,
            @Param("sensorCode") String sensorCode,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("codeIotUser") String codeIotUser,
            @Param("status") Boolean status,
            @Param("userPhone") String userPhone,
            @Param("userId") Integer userId
    );
}
