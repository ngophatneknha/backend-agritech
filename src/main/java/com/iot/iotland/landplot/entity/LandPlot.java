package com.iot.iotland.landplot.entity;

import java.math.BigDecimal;

import com.iot.iotland.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LandPlot extends BaseEntity {
        private int landPlotId;
        private String codeIotLandplot;

        // FK
        private int domainId;
        private String codeIotDomain;
        private String domainName;
        private int userId;
        private String codeIotUser;
        private String userName;
        private String phoneNumber;

        private String name;
        private BigDecimal area;
        private String soilType;

        private Double longitude;
        private Double latitude;
}