package com.smartcampus.course.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.course.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
    @Select("SELECT * FROM schedule WHERE course_id = #{courseId}")
    List<Schedule> selectByCourseId(Long courseId);

    @Select("SELECT s.* FROM schedule s 
             JOIN course_selection cs ON s.course_id = cs.course_id 
             WHERE cs.user_id = #{userId}")
    List<Schedule> selectByUserId(Long userId);
}