package com.iot.iotland.common.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class AppDateTime {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private AppDateTime() {
    }

    public static LocalDateTime nowUtc7() {
        return LocalDateTime.now(APP_ZONE);
    }
}
