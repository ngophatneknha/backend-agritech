package com.iot.iotland.mqtt.mapper;

import com.iot.iotland.mqtt.entity.MqttCommand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MqttCommandMapper {

    int insertNewMqttCommand(MqttCommand mqttCommand);

    int update(MqttCommand mqttCommand);

//    int updateStatus(@Param("id") Integer id,
//                     @Param("status") MqttCommandStatus status);

    int increaseRetry(@Param("id") Integer id);

    int deleteById(Integer id);

    MqttCommand findById(Integer id);

    MqttCommand findByCommandId(String commandId);

    List<MqttCommand> findAll();

    List<MqttCommand> findAllPaged(@Param("size") int size,
                                   @Param("offset") int offset);

//    List<MqttCommand> findByStatus(MqttCommandStatus status);

    List<MqttCommand> findTimeoutCommands();

    long countAll();

    boolean existsByCommandId(String commandId);
}

