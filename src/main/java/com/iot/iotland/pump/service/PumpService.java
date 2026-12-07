package com.iot.iotland.pump.service;

import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.common.handlers.PageResponse;

import java.util.List;

public interface PumpService {
    List<PumpDtoResponse> findAll();

    PumpDtoResponse findById(int idPump);

    List<PumpDtoResponse> findAllByDomainId(String idDomain);

    PumpDtoResponse findNewPump();

    PumpDtoResponse findByCodePump(String codePump);

    Integer insertPump(PumpDtoRequest pumpDtoRequest);

    Integer updatePump(int idPump, PumpDtoRequest pumpDtoRequest);

    Integer deletePump(int idPump);

    PageResponse<PumpDtoResponse> findAllPaged(int page, int size, String iotCodePump, String iotCodeDomain);

    boolean existsById(int idPump);

    boolean existsByDomainId(String idDomain);

    boolean existsByCodePump(String codePump);

    long countAll();

    Integer updateCode(int idPump, String code);

    int countByCodePump(String codePump);

}
