package com.iot.iotland.app_content.entity;

import com.iot.iotland.common.entity.BaseEntity;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaticPage extends BaseEntity {

    private Long id;

    private String title;

    private String slug;

    private String content;

    private String status;

}