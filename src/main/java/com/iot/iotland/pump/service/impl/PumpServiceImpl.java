package com.iot.iotland.pump.service.impl;

import com.iot.iotland.common.enums.ErrorCode;
import com.iot.iotland.common.exception.AppException;
import com.iot.iotland.common.handlers.PageResponse;
import com.iot.iotland.pump.converter.PumpConvert;
import com.iot.iotland.pump.dto.request.PumpDtoRequest;
import com.iot.iotland.pump.dto.response.PumpDtoResponse;
import com.iot.iotland.pump.entity.Pump;
import com.iot.iotland.pump.mapper.PumpMapper;
import com.iot.iotland.pump.service.PumpService;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.domain.entity.Domain;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PumpServiceImpl implements PumpService {

    private final PumpMapper pumpMapper;
    private final DomainMapper domainMapper;
    private final com.iot.iotland.common.utils.IoTCodeGenerator codeGenerator;

    @Override
    public List<PumpDtoResponse> findAll() {
        try {
            return PumpConvert.listEntityToListResponse(pumpMapper.findAll());
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách pump", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PumpDtoResponse findById(int idPump) {
        if (idPump <= 0) {
            log.warn("ID pump không hợp lệ: {}", idPump);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            Pump pump = pumpMapper.findById(idPump);
            if (pump == null) {
                log.warn("Không tìm thấy pump với ID: {}", idPump);
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
            return PumpConvert.entityToResponse(pump);
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm pump với ID: " + idPump, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PumpDtoResponse findNewPump() {
        try {
            Pump pump = pumpMapper.findNewPump();
            return PumpConvert.entityToResponse(pump);
        } catch (Exception e) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PumpDtoResponse> findAllByDomainId(String idDomain) {
        try {
            List<Pump> pumps = pumpMapper.findByDomainId(idDomain);
            if(ObjectUtils.isEmpty(pumps)){
                return Collections.emptyList();
            }
            return PumpConvert.listEntityToListResponse(pumps);
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm pumps của domain: " + idDomain, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PumpDtoResponse findByCodePump(String codePump) {
        try {
            Pump pump = pumpMapper.findByCodePump(codePump);
            if (pump == null) {
                log.warn("Không tìm thấy pump với code: {}", codePump);
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
            return PumpConvert.entityToResponse(pump);
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm pump với code: " + codePump, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public Integer insertPump(PumpDtoRequest pumpDtoRequest) {
        if (pumpDtoRequest == null) {
            log.warn("Tham số đầu vào không hợp lệ");
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            // Validate domain exists
            Domain domain = domainMapper.findByCodeIotDomain(pumpDtoRequest.getIdDomain());
            if (domain == null) {
                log.warn("Domain không tồn tại: {}", pumpDtoRequest.getIdDomain());
                throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
            }

            Pump insert = PumpConvert.convertDtoRequestToEntity(pumpDtoRequest);
            if (insert == null) {
                log.warn("Lỗi khi chuyển đổi DTO thành Entity");
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }

            int rows = pumpMapper.insert(insert);
            if (rows <= 0) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }

            // Generate and update code: {iot_code_domain}$MB{pumpId}
            String code = codeGenerator.generatePumpCode(insert.getIdPump(), pumpDtoRequest.getIdDomain());
            pumpMapper.updateCode(insert.getIdPump(), code);

            return rows;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi thêm mới pump", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public Integer updatePump(int idPump, PumpDtoRequest pumpDtoRequest) {
        // Validate: pump must exist
        if (!pumpMapper.existsById(idPump)) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // Validate domain exists
        Domain domain = domainMapper.findByCodeIotDomain(pumpDtoRequest.getIdDomain());
        if (domain == null) {
            log.warn("Domain không tồn tại: {}", pumpDtoRequest.getIdDomain());
            throw new AppException(ErrorCode.NOT_FOUND_DOMAIN);
        }

        var update = PumpConvert.convertDtoRequestToEntity(pumpDtoRequest);
        if (update == null) {
            log.warn("Lỗi khi chuyển đổi DTO thành Entity");
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        update.setIdPump(idPump);

        return pumpMapper.update(update);
    }

    @Override
    @Transactional
    public Integer deletePump(int idPump) {
        if (idPump <= 0) {
            log.warn("ID pump không hợp lệ: {}", idPump);
            throw new AppException(ErrorCode.INVALID_INPUT);
        }

        try {
            // Kiểm tra pump có tồn tại không
            if (!pumpMapper.existsById(idPump)) {
                log.warn("Không tìm thấy pump với ID: {}", idPump);
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }

            // Thực hiện xóa
            int result = pumpMapper.deleteById(idPump);
            if (result <= 0) {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
            return result;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi xóa pump với ID: " + idPump, e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PumpDtoResponse> findAllPaged(int page, int size, String iotCodePump, String iotCodeDomain) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10; // Giá trị mặc định
        }

        try {
            int offset = (page - 1) * size;
            List<Pump> pumps = pumpMapper.findAllPaged(offset, size, iotCodePump, iotCodeDomain);
            long total = pumpMapper.countAll(iotCodePump, iotCodeDomain);

            List<PumpDtoResponse> responses = PumpConvert.listEntityToListResponse(pumps);

            return PageResponse.<PumpDtoResponse>builder()
                    .pageNumber(page)
                    .pageSize(size)
                    .totalElements(total)
                    .content(responses)
                    .build();
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách pump có phân trang", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public boolean existsById(int idPump) {
        return pumpMapper.existsById(idPump);
    }

    @Override
    public boolean existsByDomainId(String idDomain) {
        return pumpMapper.existsByDomainId(idDomain);
    }

    @Override
    public boolean existsByCodePump(String codePump) {
        return pumpMapper.existsByCodePump(codePump);
    }

    @Override
    public long countAll() {
        return pumpMapper.countAll(null, null);
    }

    @Override
    public Integer updateCode(int idPump, String code) {
        return pumpMapper.updateCode(idPump, code);
    }

    @Override
    public int countByCodePump(String codePump) {
        return pumpMapper.countByCodePump(codePump);
    }

}
