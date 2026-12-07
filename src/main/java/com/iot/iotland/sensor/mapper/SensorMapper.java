package com.iot.iotland.sensor.mapper;

import java.util.List;

import com.iot.iotland.sensor.dto.response.SensorDtoResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.iot.iotland.sensor.entity.Sensor;

@Mapper
public interface SensorMapper {

    /**
     * Lấy thông tin một Sensor theo ID.
     * @param sensorId ID của cảm biến cần lấy thông tin.
     * @return Đối tượng Sensor tương ứng với ID, hoặc null nếu không tìm thấy.
     */
    Sensor findById(@Param("sensorId") int sensorId);

    /**
     * Lấy danh sách tất cả các Sensor từ cơ sở dữ liệu.
     * @return Danh sách các đối tượng Sensor.
     */
    List<Sensor> findAll();

    /**
     * Thêm mới một Sensor.
     * @param sensor Đối tượng Sensor cần thêm.
     * @return Số lượng cảm biến được thêm vào cơ sở dữ liệu.
     */
    int insert( Sensor sensor);

    /**
     * Cập nhật thông tin của một Sensor.
     * @param sensor Đối tượng Sensor cần cập nhật.
     * @return Số lượng cảm biến được cập nhật trong cơ sở dữ liệu.
     */
    int update(Sensor sensor);

    /**
     * Xóa một Sensor theo ID.
     * @param sensorId ID của cảm biến cần xóa.
     * @return Số lượng cảm biến được xóa trong cơ sở dữ liệu.
     */
    int delete(@Param("sensorId") int sensorId);

    /**
     * Lấy thông tin một Sensor theo mã cảm biến.
     * @param sensorCode Mã cảm biến cần lấy thông tin.
     * @return Đối tượng Sensor tương ứng với mã cảm biến, hoặc null nếu không tìm thấy.
     */
    Sensor findBySensorCode(@Param("sensorCode") String sensorCode);

    /**
     * Lấy thông tin các Sensor theo trạng thái.
     * @param status Trạng thái cần lấy thông tin.
     * @return Danh sách các cảm biến thuộc trạng thái tương ứng.
     */
    List<Sensor> findByStatus(@Param("status") boolean status);

    /**
     * Lấy thông tin các Sensor theo ID của Land Plot.
     * @param landPlotId ID của Land Plot cần lấy thông tin.
     * @return Danh sách các cảm biến thuộc Land Plot tương ứng.
     */
    List<Sensor> findByLandPlotId(@Param("landPlotId") int landPlotId);

    /**
     * Lấy danh sách các Sensor theo Domain ID.
     * @param domainId ID của Domain cần lấy thông tin.
     * @return Danh sách các cảm biến thuộc Domain tương ứng.
     */
    List<Sensor> findByDomainId(@Param("domainId") int domainId);

    /**
     * Lấy thông tin các Sensor theo User ID.
     * @param userId ID của User cần lấy thông tin.
     * @return Danh sách cảm biến thuộc User tương ứng.
     */
    List<Sensor> findByUserId(@Param("userId") int userId);

    /**
     * Lấy danh sách các Sensor theo phân trang.
     * @param offset Vị trí bắt đầu lấy dữ liệu.
     * @param size Số lượng cảm biến lấy ra.
     * @return Danh sách các cảm biến theo phân trang.
     */
    List<Sensor> findAllPaged(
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
            @Param("userName") String userName
    );

    /**
     * Kiểm tra xem Land Plot ID có tồn tại không.
     * @param landPlotId ID của land plot cần kiểm tra.
     * @return true nếu tồn tại.
     */
    boolean existsLandPlotById(@Param("landPlotId") int landPlotId);

    /**
     * Kiểm tra xem Domain ID có tồn tại không.
     * @param domainId ID của domain cần kiểm tra.
     * @return true nếu tồn tại.
     */
    boolean existsDomainById(@Param("domainId") int domainId);

    /**
     * Kiểm tra xem User ID có tồn tại không.
     * @param userId ID của user cần kiểm tra.
     * @return true nếu tồn tại.
     */
    boolean existsUserById(@Param("userId") int userId);

    /**
     * Kiểm tra xem Sensor ID có tồn tại không (cho update/delete).
     * @param sensorId ID của sensor cần kiểm tra.
     * @return true nếu tồn tại.
     */
    boolean existsById(@Param("sensorId") int sensorId);

    /**
     * Kiểm tra xem Sensor Code đã tồn tại chưa.
     * @param sensorCode Mã Cảm biến cần kiểm tra.
     * @return true nếu đã tồn tại.
     */
    boolean existsBySensorCode(@Param("sensorCode") String sensorCode);

    /**
     * Kiểm tra xem Sensor Code đã tồn tại chưa (loại trừ ID cụ thể - cho update).
     * @param sensorCode Mã Cảm biến cần kiểm tra.
     * @param sensorId ID cần loại trừ.
     * @return true nếu đã tồn tại.
     */
    boolean existsBySensorCodeAndNotId(@Param("sensorCode") String sensorCode, @Param("sensorId") int sensorId);

    /**
     * Lấy số lượng các Sensor.
     * @return Số lượng các cảm biến.
     */
    int count();

    /**
     * Lấy số lượng các Sensor theo trạng thái.
     * @param status Trạng thái cần lấy thông tin.
     * @return Số lượng các cảm biến thuộc trạng thái tương ứng.
     */
    int countByStatus(@Param("status") boolean status);

    /**
     * Lấy số lượng Sensor theo Land Plot ID.
     * @param landPlotId ID lô đất.
     * @return Số lượng sensor trong lô đất.
     */
    int countByLandPlotId(@Param("landPlotId") int landPlotId);

    /**
     * Lấy số lượng Sensor theo Domain ID.
     * @param domainId ID miền.
     * @return Số lượng sensor trong domain.
     */
    int countByDomainId(@Param("domainId") int domainId);

    /**
     * Lấy số lượng Sensor theo User ID.
     * @param userId ID người dùng.
     * @return Số lượng sensor của user.
     */
    int countByUserId(@Param("userId") int userId);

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

    /**
     * Tìm các sensor chưa có sensor_code.
     */
    List<Sensor> findWithoutCode();

    /**
     * Cập nhật sensor_code cho sensor theo id.
     */
    int updateCode(@Param("sensorId") int sensorId, @Param("sensorCode") String sensorCode);

    /**
     * Cập nhật trạng thái tưới tiêu của sensor.
     * @param sensorId ID của sensor
     * @param status Trạng thái mới (true = đang tưới, false = tắt)
     * @param updatedBy ID người dùng cập nhật
     * @return Số lượng sensor được cập nhật
     */
    int updateStatus(@Param("sensorId") int sensorId, @Param("status") boolean status, @Param("updatedBy") Integer updatedBy);

    int updateThresholds(Sensor sensor);

    // (method mới) trả về DTO có codeIot*
    List<SensorDtoResponse> findAllPagedDto(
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
            @Param("userName") String userName
    );
}
