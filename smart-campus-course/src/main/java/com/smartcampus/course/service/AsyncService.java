package com.smartcampus.course.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AsyncService {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Async
    public void notifyCourseSelection(Long userId, Long courseId) {
        // 发送选课成功通知到消息队列
        String message = "User " + userId + " selected course " + courseId;
        rabbitTemplate.convertAndSend("course.exchange", "course.selection", message);
    }

    @Async
    public void notifyCourseDrop(Long userId, Long courseId) {
        // 发送退课成功通知到消息队列
        String message = "User " + userId + " dropped course " + courseId;
        rabbitTemplate.convertAndSend("course.exchange", "course.drop", message);
    }
}