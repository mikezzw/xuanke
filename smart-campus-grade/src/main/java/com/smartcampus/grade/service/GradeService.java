package com.smartcampus.grade.service;

import com.smartcampus.grade.entity.Grade;
import com.smartcampus.grade.mapper.GradeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class GradeService {

    @Resource
    private GradeMapper gradeMapper;

    @Resource
    private com.smartcampus.course.utils.RedisUtil redisUtil;

    public List<Grade> getGradesByUserId(Long userId) {
        String cacheKey = "grade:user:" + userId;
        Object cachedGrades = redisUtil.get(cacheKey);
        if (cachedGrades != null) {
            return (List<Grade>) cachedGrades;
        }
        List<Grade> grades = gradeMapper.selectByUserId(userId);
        if (!grades.isEmpty()) {
            redisUtil.set(cacheKey, grades, 10, java.util.concurrent.TimeUnit.MINUTES);
        }
        return grades;
    }

    public List<Grade> getGradesByCourseId(Long courseId) {
        return gradeMapper.selectByCourseId(courseId);
    }

    public Grade getGradeByUserIdAndCourseId(Long userId, Long courseId) {
        return gradeMapper.selectByUserIdAndCourseId(userId, courseId);
    }

    @Transactional
    public boolean addGrade(Grade grade) {
        // 检查是否已存在成绩记录
        Grade existing = gradeMapper.selectByUserIdAndCourseId(grade.getUserId(), grade.getCourseId());
        if (existing != null) {
            return false;
        }
        return gradeMapper.insert(grade) > 0;
    }

    @Transactional
    public boolean updateGrade(Grade grade) {
        return gradeMapper.updateById(grade) > 0;
    }

    @Transactional
    public boolean deleteGrade(Long id) {
        return gradeMapper.deleteById(id) > 0;
    }

    public double calculateGPA(Long userId) {
        List<Grade> grades = gradeMapper.selectByUserId(userId);
        if (grades.isEmpty()) {
            return 0.0;
        }

        double totalScore = 0.0;
        int totalCredits = 0;

        for (Grade grade : grades) {
            // 这里需要根据课程获取学分，暂时简化处理
            totalScore += grade.getScore();
            totalCredits += 3; // 假设每门课程3学分
        }

        return totalScore / totalCredits;
    }
}