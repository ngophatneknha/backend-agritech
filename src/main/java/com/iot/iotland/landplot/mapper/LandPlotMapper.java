package com.iot.iotland.landplot.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.iot.iotland.landplot.entity.LandPlot;

@Mapper
public interface LandPlotMapper {

    /**
     * @param offset offset bản ghi
     * @param limit  số bản ghi / trang
     * @return danh sách LandPlot
     */
    List<LandPlot> findAllPaged(@Param("offset") int offset,
                                @Param("limit") int limit);

    /**
     * @param landPlotId id plot
     * @return LandPlot hoặc null
     */
    LandPlot findById(@Param("landPlotId") int landPlotId);

    /**
     * Tìm LandPlot theo code
     *
     * @param codeIotLandplot code lô đất
     * @return LandPlot hoặc null
     */
    LandPlot findByCode(@Param("codeIotLandplot") String codeIotLandplot);

    /**
     * @param domainId id miền
     * @return LandPlot hoặc null
     */
    LandPlot findByDomainId(@Param("domainId") int domainId);

    /**
     * @param landPlot entity cần tạo
     * @return số dòng ảnh hưởng
     */
    int insert(LandPlot landPlot);

    /**
     * @param landPlot entity cần cập nhật
     * @return số dòng ảnh hưởng
     */
    int update(LandPlot landPlot);

    /**
     * @param landPlotId      id của Mảnh đất
     * @param updatedBy       người cập nhật
     * @param codeIotLandplot code của Mảnh đất
     * @return số dòng ảnh hưởng
     */
    int updateCode(@Param("landPlotId") Integer landPlotId,
                   @Param("updatedBy") Integer updatedBy,
                   @Param("codeIotLandplot") String codeIotLandplot);

    /**
     * @param landPlotId id plot cần xóa
     * @return số dòng ảnh hưởng
     */
    int delete(@Param("landPlotId") int landPlotId);

    /**
     * @return tổng số bản ghi
     */
    long countAll();

    //NEW: GET BY REFERENCE METHODS

    /**
     * Tìm LandPlot theo tên
     *
     * @param name tên lô đất
     * @return LandPlot hoặc null
     */
    LandPlot findByName(@Param("name") String name);

    /**
     * Tìm tất cả các LandPlots thuộc về một miền cụ thể
     *
     * @param domainId id miền
     * @return danh sách LandPlot thuộc domain
     */
    List<LandPlot> findAllByDomainId(@Param("domainId") int domainId);

    /**
     * Find all LandPlots by user ID
     *
     * @param userId id người dùng
     * @return danh sách LandPlot của user
     */
    List<LandPlot> findAllByUserId(@Param("userId") int userId);

    /**
     * Tìm lô đất theo loại đất
     *
     * @param soilType loại đất
     * @return danh sách LandPlot có cùng loại đất
     */
    List<LandPlot> findBySoilType(@Param("soilType") String soilType);

    /**
     * Find LandPlots by user and domain
     *
     * @param userId   id người dùng
     * @param domainId id miền
     * @return danh sách LandPlot của user trong domain
     */
    List<LandPlot> findByUserIdAndDomainId(@Param("userId") int userId,
                                           @Param("domainId") int domainId);

    // SEARCH PAGEABLE

    /**
     * Tìm kiếm LandPlot theo toàn bộ field.
     *
     * @param keyword         từ khoá
     * @param landPlotId      id lô đất (id_plot)
     * @param codeIotLandplot code lô đất
     * @param name            tên lô đất
     * @param soilType        loại đất
     * @param domainId        id miền
     * @param codeIotDomain   code Vùng trồng
     * @param domainName      tên miền
     * @param userId          id người dùng sở hữu lô đất
     * @param codeIotUser     code người dùng
     * @param userName        tên người dùng sở hữu lô đất
     * @param limit           số bản ghi trả về
     * @param offset          vị trí bắt đầu
     * @return danh sách LandPlot thoả điều kiện tìm kiếm
     */
    List<LandPlot> searchLandPlots(
            @Param("keyword") String keyword,
            @Param("landPlotId") Integer landPlotId,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("name") String name,
            @Param("soilType") String soilType,
            @Param("domainId") Integer domainId,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("domainName") String domainName,
            @Param("userId") Integer userId,
            @Param("codeIotUser") String codeIotUser,
            @Param("userName") String userName,
            @Param("phoneNumber") String phoneNumber,
            @Param("limit") Integer limit,
            @Param("offset") Integer offset
    );

    /**
     * Đếm tổng LandPlot theo toàn bộ field
     * Sử dụng để tính toán totalPages và totalElement
     *
     * @param keyword         từ khoá
     * @param landPlotId      id lô đất (id_plot)
     * @param codeIotLandplot code lô đất
     * @param name            tên lô đất
     * @param soilType        loại đất
     * @param domainId        id miền
     * @param codeIotDomain   code Vùng trồng
     * @param domainName      tên miền
     * @param userId          id người dùng sở hữu lô đất
     * @param codeIotUser     code người dùng
     * @param userName        tên người dùng sở hữu lô đất
     * @return tổng số bản ghi phù hợp
     */
    long countSearchLandPlots(
            @Param("keyword") String keyword,
            @Param("landPlotId") Integer landPlotId,
            @Param("codeIotLandplot") String codeIotLandplot,
            @Param("name") String name,
            @Param("soilType") String soilType,
            @Param("domainId") Integer domainId,
            @Param("codeIotDomain") String codeIotDomain,
            @Param("domainName") String domainName,
            @Param("userId") Integer userId,
            @Param("codeIotUser") String codeIotUser,
            @Param("userName") String userName,
            @Param("phoneNumber") String phoneNumber
    );

    // NEW:VALIDATION/CONFIRM METHODS

    /**
     * Check if LandPlot name exists
     *
     * @param name tên lô đất
     * @return true nếu tồn tại
     */
    boolean existsByName(@Param("name") String name);

    /**
     * Check if LandPlot name exists (excluding specific ID - for update)
     *
     * @param name       tên lô đất
     * @param landPlotId id cần loại trừ
     * @return true nếu tồn tại
     */
    boolean existsByNameAndNotId(@Param("name") String name,
                                 @Param("landPlotId") int landPlotId);

    /**
     * Check if User exists (foreign key validation)
     *
     * @param userId id người dùng
     * @return true nếu user tồn tại
     */
    boolean existsUserById(@Param("userId") int userId);

    /**
     * Check if Domain exists (foreign key validation)
     *
     * @param domainId id miền
     * @return true nếu domain tồn tại
     */
    boolean existsDomainById(@Param("domainId") int domainId);

    /**
     * Check if coordinates are already used
     *
     * @param longitude kinh độ
     * @param latitude  vĩ độ
     * @return true nếu tọa độ đã được sử dụng
     */
    boolean existsByCoordinates(@Param("longitude") Double longitude,
                                @Param("latitude") Double latitude);

    /**
     * Check if coordinates are already used (excluding specific ID - for update)
     *
     * @param longitude  kinh độ
     * @param latitude   vĩ độ
     * @param landPlotId id cần loại trừ
     * @return true nếu tọa độ đã được sử dụng
     */
    boolean existsByCoordinatesAndNotId(@Param("longitude") Double longitude,
                                        @Param("latitude") Double latitude,
                                        @Param("landPlotId") int landPlotId);

    /**
     * Check if LandPlot exists (for update)
     *
     * @param landPlotId id lô đất
     * @return true nếu lô đất tồn tại
     */
    boolean existsById(@Param("landPlotId") int landPlotId);

    /**
     * Check if LandPlot exists by code
     *
     * @param codeIotLandplot code lô đất
     * @return true nếu lô đất tồn tại
     */
    boolean existsByCode(@Param("codeIotLandplot") String codeIotLandplot);

}