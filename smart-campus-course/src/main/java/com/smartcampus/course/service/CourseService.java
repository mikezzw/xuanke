package com.smartcampus.course.service;

import com.smartcampus.course.entity.Course;
import com.smartcampus.course.entity.CourseSelection;
import com.smartcampus.course.mapper.CourseMapper;
import com.smartcampus.course.mapper.CourseSelectionMapper;
import com.smartcampus.course.utils.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CourseService {

    @Resource
    private CourseMapper courseMapper;

    @Resource
    private CourseSelectionMapper courseSelectionMapper;

    @Resource
    private RedisUtil redisUtil;

    private static final String COURSE_STOCK_KEY = "course:stock:";
    private static final String COURSE_LOCK_KEY = "course:lock:";

    public List<Course> getAvailableCourses(int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Course> pagination = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Course> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.gt("capacity", "enrolled");
        return courseMapper.selectPage(pagination, queryWrapper).getRecords();
    }

    public Course getCourseById(Long id) {
        String cacheKey = "course:info:" + id;
        Object cachedCourse = redisUtil.get(cacheKey);
        if (cachedCourse != null) {
            return (Course) cachedCourse;
        }
        Course course = courseMapper.selectById(id);
        if (course != null) {
            redisUtil.set(cacheKey, course, 30, TimeUnit.MINUTES);
        }
        return course;
    }

    @Resource
    private CourseConflictService courseConflictService;

    @Resource
    private AsyncService asyncService;

    @Transactional
    public boolean selectCourse(Long userId, Long courseId) {
        // 检查是否已经选课
        CourseSelection existing = courseSelectionMapper.selectByUserIdAndCourseId(userId, courseId);
        if (existing != null) {
            return false;
        }

        // 检查课程冲突
        if (courseConflictService.checkConflict(userId, courseId)) {
            return false;
        }

        // 尝试获取分布式锁
        String lockKey = COURSE_LOCK_KEY + courseId;
        boolean locked = redisUtil.setIfAbsent(lockKey, userId, 3, TimeUnit.SECONDS);
        if (!locked) {
            return false;
        }

        try {
            // 预减库存
            String stockKey = COURSE_STOCK_KEY + courseId;
            Long stock = redisUtil.decrement(stockKey);
            if (stock < 0) {
                // 库存不足，恢复库存
                redisUtil.increment(stockKey);
                return false;
            }

            // 数据库层面检查并更新库存
            int result = courseMapper.incrementEnrolled(courseId);
            if (result == 0) {
                // 更新失败，恢复Redis库存
                redisUtil.increment(stockKey);
                return false;
            }

            // 创建选课记录
            CourseSelection selection = new CourseSelection();
            selection.setUserId(userId);
            selection.setCourseId(courseId);
            selection.setStatus(1);
            courseSelectionMapper.insert(selection);

            // 异步通知
            asyncService.notifyCourseSelection(userId, courseId);

            return true;
        } finally {
            // 释放锁
            redisUtil.delete(lockKey);
        }
    }

    @Transactional
    public boolean dropCourse(Long userId, Long courseId) {
        // 检查是否存在选课记录
        CourseSelection selection = courseSelectionMapper.selectByUserIdAndCourseId(userId, courseId);
        if (selection == null) {
            return false;
        }

        // 删除选课记录
        courseSelectionMapper.deleteById(selection.getId());

        // 恢复库存
        courseMapper.decrementEnrolled(courseId);
        String stockKey = COURSE_STOCK_KEY + courseId;
        redisUtil.increment(stockKey);

        // 异步通知
        asyncService.notifyCourseDrop(userId, courseId);

        return true;
    }

    public List<CourseSelection> getSelectedCourses(Long userId) {
        return courseSelectionMapper.selectByUserId(userId);
    }

    // 初始化课程库存到Redis
    public void initCourseStock(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course != null) {
            int stock = course.getCapacity() - course.getEnrolled();
            String stockKey = COURSE_STOCK_KEY + courseId;
            redisUtil.set(stockKey, stock, 24, TimeUnit.HOURS);
        }
    }
}