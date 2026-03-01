package com.smartcampus.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.grade.entity.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GradeMapper extends BaseMapper<Grade> {
    @Select("SELECT * FROM grade WHERE user_id = #{userId}")
    List<Grade> selectByUserId(Long userId);

    @Select("SELECT * FROM grade WHERE course_id = #{courseId}")
    List<Grade> selectByCourseId(Long courseId);

    @Select("SELECT * FROM grade WHERE user_id = #{userId} AND course_id = #{courseId}")
    Grade selectByUserIdAndCourseId(Long userId, Long courseId);
}