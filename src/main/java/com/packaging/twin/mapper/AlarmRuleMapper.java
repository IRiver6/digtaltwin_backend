package com.packaging.twin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.packaging.twin.model.entity.AlarmRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AlarmRuleMapper extends BaseMapper<AlarmRule> {

    @Select("SELECT * FROM alarm_rules WHERE (device_id = #{deviceId} OR device_id IS NULL) AND enabled = 1")
    List<AlarmRule> selectApplicableRules(@Param("deviceId") String deviceId);

    @Select("SELECT * FROM alarm_rules WHERE device_type = #{deviceType} AND enabled = 1")
    List<AlarmRule> selectByDeviceType(@Param("deviceType") String deviceType);

    @Select("SELECT * FROM alarm_rules WHERE enabled = 1")
    List<AlarmRule> selectAllEnabled();
}