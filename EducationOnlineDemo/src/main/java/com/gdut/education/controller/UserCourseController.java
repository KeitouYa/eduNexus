package com.gdut.education.controller;

import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import com.gdut.education.pojo.UserCourse;
import com.gdut.education.pojo.vo.UsersInCourseInfo;
import com.gdut.education.result.Result;
import com.gdut.education.service.UserCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname UserCourseController
 * @Description User-Course relationship management controller
 * @Author 吴明慧
 * @Date 2022/10/19 9:49
 * @Version 1.0
 */
@RestController
@RequestMapping("/userCourse")
public class UserCourseController {
    @Autowired
    private UserCourseService userCourseService;

    /**
     * Get all users in a course
     */
    @RequestMapping("/getUsersByCourseId")
    public Result<List<UsersInCourseInfo>> getUsersByCourseId(int courseId){
        if(courseId == 0){
            return new Result(1,"Invalid course ID!");
        }
        List<UsersInCourseInfo> users = userCourseService.selectUserInCourseByCourseId(courseId);
        if(users == null){
            return new Result(0,"No students in this course!");
        }else {
            return new Result(0,"All course members!",users,(long)users.size());
        }
    }

    /**
     * Get courses by user ID (for students)
     */
    @RequestMapping("/getCoursesByUserId")
    public Result<List<Course>> getCoursesByUserId(int userId){
        if(userId == 0){
            return new Result(1,"Invalid user ID!");
        }
        List<Course> courses = userCourseService.getCoursesByUserId(userId);
        return new Result<>(0,"Query enrolled courses!",courses);
    }

    /**
     * Quit course (remove student from course)
     */
    @RequestMapping("/quitCourse")
    public Result quitCourse(int userId, int courseId){
        int result = userCourseService.deleteUserFormCourse(userId,courseId);
        if(result == 1){
            return new Result(0,"Student removed from course successfully!");
        }
        return new Result(1,"Failed to remove student, please try again!");
    }

    /**
     * Join course
     */
    @RequestMapping("/joinCourse")
    public Result joinCourse(int userId, String code){
        return userCourseService.joinCourse(userId,code);
    }
}
