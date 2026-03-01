package com.smartcampus.course.service;

import com.smartcampus.course.entity.Schedule;
import com.smartcampus.course.mapper.ScheduleMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CourseConflictService {

    @Resource
    private ScheduleMapper scheduleMapper;

    /**
     * 检测课程是否与已选课程冲突
     * @param userId 用户ID
     * @param courseId 待选课程ID
     * @return 是否冲突
     */
    public boolean checkConflict(Long userId, Long courseId) {
        // 获取用户已选课程的所有上课时间
        List<Schedule> existingSchedules = scheduleMapper.selectByUserId(userId);
        
        // 获取待选课程的上课时间
        List<Schedule> newSchedules = scheduleMapper.selectByCourseId(courseId);
        
        // 检查是否存在时间冲突
        for (Schedule newSchedule : newSchedules) {
            for (Schedule existingSchedule : existingSchedules) {
                if (isTimeConflict(newSchedule, existingSchedule)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * 检查两个上课时间是否冲突
     * @param s1 第一个上课时间
     * @param s2 第二个上课时间
     * @return 是否冲突
     */
    private boolean isTimeConflict(Schedule s1, Schedule s2) {
        // 检查是否是同一天
        if (!s1.getDayOfWeek().equals(s2.getDayOfWeek())) {
            return false;
        }
        
        // 检查时间是否重叠
        // 冲突条件：s1的开始时间 < s2的结束时间，且s1的结束时间 > s2的开始时间
        return s1.getStartTime() < s2.getEndTime() && s1.getEndTime() > s2.getStartTime();
    }

    /**
     * 批量检测多个课程是否与已选课程冲突
     * @param userId 用户ID
     * @param courseIds 待选课程ID列表
     * @return 冲突的课程ID列表
     */
    public List<Long> checkConflicts(Long userId, List<Long> courseIds) {
        return courseIds.stream()
                .filter(courseId -> checkConflict(userId, courseId))
                .collect(java.util.stream.Collectors.toList());
    }
}