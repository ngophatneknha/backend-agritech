package com.iot.iotland.mqtt.mapper;

import com.iot.iotland.mqtt.entity.DomainUserDevicePair;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DomainHeartbeatMapper {

    @Select("""
            SELECT d.code_iot_domain AS device_code,
                   u.code_iot_user   AS account_code
            FROM u_domain d
            JOIN sys_user u ON d.user_id = u.user_id
            WHERE d.code_iot_domain IS NOT NULL
              AND d.code_iot_domain <> ''
              AND u.code_iot_user IS NOT NULL
              AND u.code_iot_user <> ''
            """)
    List<DomainUserDevicePair> findAllAccountDevicePairs();
}
