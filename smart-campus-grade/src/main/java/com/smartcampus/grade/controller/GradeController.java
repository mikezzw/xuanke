package com.smartcampus.grade.controller;

import com.smartcampus.grade.entity.Grade;
import com.smartcampus.grade.service.GradeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/grade")
public class GradeController {

    @Resource
    private GradeService gradeService;

    @GetMapping("/user/{userId}")
    public List<Grade> getGradesByUserId(@PathVariable Long userId) {
        return gradeService.getGradesByUserId(userId);
    }

    @GetMapping("/course/{courseId}")
    public List<Grade> getGradesByCourseId(@PathVariable Long courseId) {
        return gradeService.getGradesByCourseId(courseId);
    }

    @PostMapping("/add")
    public Map<String, Object> addGrade(@RequestBody Grade grade) {
        boolean result = gradeService.addGrade(grade);
        return Map.of("success", result, "message", result ? "添加成功" : "添加失败");
    }

    @PutMapping("/update")
    public Map<String, Object> updateGrade(@RequestBody Grade grade) {
        boolean result = gradeService.updateGrade(grade);
        return Map.of("success", result, "message", result ? "更新成功" : "更新失败");
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteGrade(@PathVariable Long id) {
        boolean result = gradeService.deleteGrade(id);
        return Map.of("success", result, "message", result ? "删除成功" : "删除失败");
    }

    @GetMapping("/gpa/{userId}")
    public Map<String, Object> calculateGPA(@PathVariable Long userId) {
        double gpa = gradeService.calculateGPA(userId);
        return Map.of("gpa", gpa);
    }
}