package com.smartcampus.course.service;

import com.smartcampus.course.entity.Course;
import com.smartcampus.course.entity.CourseSelection;
import com.smartcampus.course.mapper.CourseMapper;
import com.smartcampus.course.mapper.CourseSelectionMapper;
import com.smartcampus.course.utils.RedisUtil;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CourseServiceTest {

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private CourseSelectionMapper courseSelectionMapper;

    @Mock
    private RedisUtil redisUtil;

    @Mock
    private CourseConflictService courseConflictService;

    @Mock
    private AsyncService asyncService;

    @InjectMocks
    private CourseService courseService;

    @Test
    public void testSelectCourseSuccess() {
        // 模拟数据
        Long userId = 1L;
        Long courseId = 1L;
        Course course = new Course();
        course.setId(courseId);
        course.setCapacity(10);
        course.setEnrolled(5);

        // 模拟方法调用
        when(courseSelectionMapper.selectByUserIdAndCourseId(userId, courseId)).thenReturn(null);
        when(courseConflictService.checkConflict(userId, courseId)).thenReturn(false);
        when(redisUtil.setIfAbsent(anyString(), any(), anyLong(), any())).thenReturn(true);
        when(redisUtil.decrement(anyString())).thenReturn(4L);
        when(courseMapper.incrementEnrolled(courseId)).thenReturn(1);

        // 执行测试
        boolean result = courseService.selectCourse(userId, courseId);

        // 验证结果
        assertTrue(result);
        verify(courseSelectionMapper, times(1)).insert(any(CourseSelection.class));
        verify(asyncService, times(1)).notifyCourseSelection(userId, courseId);
    }

    @Test
    public void testSelectCourseConflict() {
        // 模拟数据
        Long userId = 1L;
        Long courseId = 1L;

        // 模拟方法调用
        when(courseSelectionMapper.selectByUserIdAndCourseId(userId, courseId)).thenReturn(null);
        when(courseConflictService.checkConflict(userId, courseId)).thenReturn(true);

        // 执行测试
        boolean result = courseService.selectCourse(userId, courseId);

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testSelectCourseStockOut() {
        // 模拟数据
        Long userId = 1L;
        Long courseId = 1L;

        // 模拟方法调用
        when(courseSelectionMapper.selectByUserIdAndCourseId(userId, courseId)).thenReturn(null);
        when(courseConflictService.checkConflict(userId, courseId)).thenReturn(false);
        when(redisUtil.setIfAbsent(anyString(), any(), anyLong(), any())).thenReturn(true);
        when(redisUtil.decrement(anyString())).thenReturn(-1L);

        // 执行测试
        boolean result = courseService.selectCourse(userId, courseId);

        // 验证结果
        assertFalse(result);
    }
}