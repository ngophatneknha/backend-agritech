package com.iot.iotland.landplot.service;

import java.util.List;

import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.domain.dto.response.DomainDtoResponse;
import com.iot.iotland.landplot.dto.request.LandPlotRequestDto;
import com.iot.iotland.landplot.dto.response.LandPlotResponseDto;

public interface LandPlotService {

    PageResponse<LandPlotResponseDto> findAllPaged(int page, int size);

    LandPlotResponseDto findById(Integer landPlotId);

    LandPlotResponseDto findByCode(String codeIotLandPlot);

    LandPlotResponseDto findByDomainId(Integer domainId);

    LandPlotResponseDto createLandPlot(LandPlotRequestDto landPlotRequestDto);

    LandPlotResponseDto updateLandPlot(
            Integer id
            , LandPlotRequestDto landPlotRequestDto);

    Integer deleteLandPlot(Integer landPlotId);

    Long countAll();

    PageResponse<LandPlotResponseDto> search(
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
    );

    List<LandPlotResponseDto> findByUserId(Integer userId);

    DomainDtoResponse getDomainByLandplotId(Integer landplot);

    PageResponse<LandPlotResponseDto> searchByUsername(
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
            , String currentUsername
    );
}
