package com.iot.iotland.common.enums;

public final class ApiPath {
    private ApiPath() {
    }

    public static final String VERSION = "/v1"; // version api

    public static final String API = "/api"; // root api

    public static class User {
        public static final String ROOT = API + VERSION + "/users"; // "/api/v1/users"
        public static final String BY_ID = ROOT + "/{id}";
        public static final String FIND_BY_USERNAME = ROOT + "/username/{username}";
    }

    public static class Domain {
        public static final String ROOT = API + VERSION + "/domains"; // "/api/v1/domains"
        public static final String BY_ID = ROOT + "/{id}";
        // public static final String BY_USER = ROOT + "/user";
    }

    public static class Sensor {
        public static final String ROOT = API + VERSION + "/sensors"; // "/api/v1/sensors"
        public static final String BY_ID = ROOT + "/{id}";
        public static final String BY_LAND_PLOT_ID = ROOT + "/land-plot/{PlotId}";
    }

    public static class LandPlot {
        public static final String ROOT = API + VERSION + "/landplots"; // "/api/v1/landplots"
        public static final String BY_ID = ROOT + "/{id}";
    }
    

    public static class SensorHistory {
        public static final String ROOT = API + VERSION + "/sensor-history"; // "/api/v1/sensor-history"
        public static final String BY_ID = ROOT + "/{id}";
    }

    public static class Mobile {
        public static final String BASE = API + VERSION + "/app";
        
        // Authentication
        public static final String LOGIN = "/auth/login";
        public static final String LOGOUT = "/auth/logout";
        public static final String REFRESH = "/auth/refresh";
        public static final String INFO = "/auth/info";
        public static final String DELETE_ACCOUNT = "/auth/delete-account/{userId}"; // Thêm {userId}
        
        // Sensor
        public static final String SENSORS = "/sensors";
        public static final String SENSOR_BY_ID = "/sensors/{id}";
        public static final String SENSOR_UPDATE_STATUS = "/sensors/{id}/status";
        public static final String SENSOR_UPDATE_THRESHOLDS = "/sensors/{id}/thresholds";
        public static final String SENSOR_HISTORY = "/sensors/history";

        //domain
        public static final String DOMAINS = "/domains";
        public static final String DOMAIN_CONNECTION_CHECK = "/domains/{codeIotDomain}/connection-check";

        //pump
        public static final String PUMPS = "/pumps";
        public static final String PUMP_BY_ID = "/pumps/{id}";
        public static final String PUMP_BY_DOMAIN = "/pumps/domain/{domainId}";
        public static final String PUMP_UPDATE_STATUS = "/pumps/{id}/status";

        //dashboard
        public static final String DASHBOARD_SUMMARY = "/dashboard/summary";
        public static final String DASHBOARD_OVERVIEW = "/dashboard/overview";
        public static final String DASHBOARD_SOIL_AVG_METRICS = "/dashboard/soil/avg-metrics";
        public static final String DASHBOARD_SOIL_QUALITY = "/dashboard/soil/quality-distribution";
        public static final String DASHBOARD_SENSOR_STATUS = "/dashboard/sensors/status";
        public static final String DASHBOARD_SENSOR_MONTHLY = "/dashboard/sensors/monthly";
        public static final String DASHBOARD_BATTERY_DISTRIBUTION = "/dashboard/battery/distribution";
        public static final String DASHBOARD_USER_ROLE = "/dashboard/users/role";
        public static final String DASHBOARD_USER_TOP = "/dashboard/users/top-by-sensors";
        public static final String DASHBOARD_USER_MONTHLY = "/dashboard/users/monthly";
        public static final String DASHBOARD_DOMAIN_TOP = "/dashboard/domains/top-by-area";
        public static final String DASHBOARD_DOMAIN_MONTHLY = "/dashboard/domains/monthly";
        public static final String DASHBOARD_PLOT_SOIL_TYPE = "/dashboard/plots/soil-type";
    }
}
