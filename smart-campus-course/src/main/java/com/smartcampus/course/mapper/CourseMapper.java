package com.smartcampus.course.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.course.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {
    @Select("SELECT * FROM course WHERE id = #{id}")
    Course selectById(Long id);

    @Select("SELECT * FROM course WHERE capacity > enrolled")
    List<Course> selectAvailableCourses();

    @Select("UPDATE course SET enrolled = enrolled + 1 WHERE id = #{id} AND capacity > enrolled")
    int incrementEnrolled(@Param("id") Long id);

    @Select("UPDATE course SET enrolled = enrolled - 1 WHERE id = #{id} AND enrolled > 0")
    int decrementEnrolled(@Param("id") Long id);
}