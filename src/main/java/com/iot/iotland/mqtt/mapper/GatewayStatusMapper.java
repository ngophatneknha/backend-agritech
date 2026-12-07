package com.iot.iotland.mqtt.mapper;

import com.iot.iotland.mqtt.entity.GatewayStatus;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GatewayStatusMapper {
    @Insert("""
            INSERT INTO mqtt_gateway_status (
                account_code, device_code, is_online, retry_count, failure_reason,
                last_checked_at, last_online_at, last_offline_at
            ) VALUES (
                #{accountCode}, #{deviceCode}, #{online}, #{retryCount}, #{failureReason},
                #{lastCheckedAt}, #{lastOnlineAt}, #{lastOfflineAt}
            ) ON DUPLICATE KEY UPDATE
                is_online = VALUES(is_online),
                retry_count = VALUES(retry_count),
                failure_reason = VALUES(failure_reason),
                last_checked_at = VALUES(last_checked_at),
                last_online_at = COALESCE(VALUES(last_online_at), last_online_at),
                last_offline_at = COALESCE(VALUES(last_offline_at), last_offline_at)
            """)
    int upsert(GatewayStatus status);

    @Select("""
            SELECT account_code AS accountCode,
                   device_code AS deviceCode,
                   is_online AS online,
                   retry_count AS retryCount,
                   failure_reason AS failureReason,
                   last_checked_at AS lastCheckedAt,
                   last_online_at AS lastOnlineAt,
                   last_offline_at AS lastOfflineAt
            FROM mqtt_gateway_status
            WHERE account_code = #{accountCode} AND device_code = #{deviceCode}
            """)
    GatewayStatus findByAccountAndDevice(String accountCode, String deviceCode);
}