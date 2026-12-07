package com.iot.iotland.pump.mapper;

import com.iot.iotland.pump.entity.Pump;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PumpMapper {
        /**
         * Insert
         * @param pump
         * @return số lượng pump được insert
         */
        int insert(Pump pump);

        /**
         * Update
         * @param pump
         * @return số lượng pump được cập nhật
         */
        int update(Pump pump);

        /**
         * Delete
         * @param idPump
         * @return số lượng pump được xóa
         */
        int deleteById(@Param("idPump") int idPump);

        /**
         * Select all
         * @return list pump
         */
        List<Pump> findAll();

        /**
         * Select by id
         * @param idPump
         * @return pump
         */
        Pump findById(@Param("idPump") int idPump);

        /**
         * Select by idDomain
         * @param idDomain
         * @return list pump
         */
        List<Pump> findByDomainId(@Param("idDomain") String idDomain);

        /**
         * Select by codePump
         * @param codePump
         * @return pump
         */
        Pump findByCodePump(@Param("codePump") String codePump);

        /**
         * Select all paged with optional search
         * 
         * @param offset
         * @param size
         * @param iotCodePump
         * @param iotCodeDomain
         * @return list pump
         */
        List<Pump> findAllPaged(@Param("offset") int offset,
                        @Param("size") int size,
                        @Param("iotCodePump") String iotCodePump,
                        @Param("iotCodeDomain") String iotCodeDomain);

        /**
         * Count all with optional search
         * 
         * @param iotCodePump
         * @param iotCodeDomain
         * @return số lượng pump
         */
        long countAll(@Param("iotCodePump") String iotCodePump,
                        @Param("iotCodeDomain") String iotCodeDomain);

        /**
         * Find newest pump
         * @return pump
         */
        Pump findNewPump();

        /** Validation helpers */
        /**
         * Kiểm tra xem id_pump có tồn tại không trước khi update/delete.
         * @param idPump
         * @return true nếu tồn tại
         */
        boolean existsById(@Param("idPump") int idPump);

        /**
         * Kiểm tra xem domain có pump nào chưa.
         * @param idDomain
         * @return true nếu tồn tại
         */
        boolean existsByDomainId(@Param("idDomain") String idDomain);

        /**
         * Kiểm tra xem mã code_pump đã tồn tại chưa
         * @param codePump
         * @return true nếu tồn tại
         */
        boolean existsByCodePump(@Param("codePump") String codePump);

        /**
         * Cập nhật riêng code_pump sau khi insert có idPump
         * @param idPump
         * @param code
         * @return số lượng pump được cập nhật
         */
        int updateCode(@Param("idPump") int idPump, @Param("code") String code);

        /**
         * Đếm số lượng pump theo code_pump
         * @param codePump
         * @return số lượng pump
         */
        int countByCodePump(@Param("codePump") String codePump);

}
