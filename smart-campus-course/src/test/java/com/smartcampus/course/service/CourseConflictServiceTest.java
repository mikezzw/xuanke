package com.smartcampus.course.service;

import com.smartcampus.course.entity.Schedule;
import com.smartcampus.course.mapper.ScheduleMapper;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
public class CourseConflictServiceTest {

    @Mock
    private ScheduleMapper scheduleMapper;

    @InjectMocks
    private CourseConflictService courseConflictService;

    @Test
    public void testCheckConflict_NoConflict() {
        // 模拟数据
        Long userId = 1L;
        Long courseId = 1L;

        // 模拟用户已选课程的时间安排
        List<Schedule> existingSchedules = new ArrayList<>();
        Schedule existingSchedule = new Schedule();
        existingSchedule.setDayOfWeek(1); // 周一
        existingSchedule.setStartTime(1); // 第一节课
        existingSchedule.setEndTime(2); // 第二节课
        existingSchedules.add(existingSchedule);

        // 模拟待选课程的时间安排
        List<Schedule> newSchedules = new ArrayList<>();
        Schedule newSchedule = new Schedule();
        newSchedule.setDayOfWeek(2); // 周二
        newSchedule.setStartTime(1); // 第一节课
        newSchedule.setEndTime(2); // 第二节课
        newSchedules.add(newSchedule);

        // 模拟方法调用
        when(scheduleMapper.selectByUserId(userId)).thenReturn(existingSchedules);
        when(scheduleMapper.selectByCourseId(courseId)).thenReturn(newSchedules);

        // 执行测试
        boolean result = courseConflictService.checkConflict(userId, courseId);

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testCheckConflict_WithConflict() {
        // 模拟数据
        Long userId = 1L;
        Long courseId = 1L;

        // 模拟用户已选课程的时间安排
        List<Schedule> existingSchedules = new ArrayList<>();
        Schedule existingSchedule = new Schedule();
        existingSchedule.setDayOfWeek(1); // 周一
        existingSchedule.setStartTime(1); // 第一节课
        existingSchedule.setEndTime(3); // 第三节课
        existingSchedules.add(existingSchedule);

        // 模拟待选课程的时间安排
        List<Schedule> newSchedules = new ArrayList<>();
        Schedule newSchedule = new Schedule();
        newSchedule.setDayOfWeek(1); // 周一
        newSchedule.setStartTime(2); // 第二节课
        newSchedule.setEndTime(4); // 第四节课
        newSchedules.add(newSchedule);

        // 模拟方法调用
        when(scheduleMapper.selectByUserId(userId)).thenReturn(existingSchedules);
        when(scheduleMapper.selectByCourseId(courseId)).thenReturn(newSchedules);

        // 执行测试
        boolean result = courseConflictService.checkConflict(userId, courseId);

        // 验证结果
        assertTrue(result);
    }
}