package com.smartcampus.course.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.course.entity.CourseSelection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseSelectionMapper extends BaseMapper<CourseSelection> {
    @Select("SELECT * FROM course_selection WHERE user_id = #{userId}")
    List<CourseSelection> selectByUserId(Long userId);

    @Select("SELECT * FROM course_selection WHERE user_id = #{userId} AND course_id = #{courseId}")
    CourseSelection selectByUserIdAndCourseId(Long userId, Long courseId);
}