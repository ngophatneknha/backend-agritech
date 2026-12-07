package com.iot.iotland.app_content.mapper;

import com.iot.iotland.app_content.entity.StaticPage;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface StaticPageMapper {

    List<StaticPage> findAll();

    StaticPage findBySlug(String slug);

    StaticPage findById(Long id);

    void insert(StaticPage page);

    int update(StaticPage page);

    int deleteById(Long id);
}