package com.gdut.education.controller;

import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;
import com.gdut.education.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname CourseController
 * @Description Course management controller
 * @Author 吴明慧
 * @Date 2022/10/18 15:52
 * @Version 1.0
 */

@RestController
@RequestMapping("/course")
public class CourseController {
    @Autowired
    private CourseService courseService;

    /**
     * Get courses by teacher ID
     * @param userId teacher's user ID
     * @return list of courses
     */
    @RequestMapping("/getCoursesByTeacherId")
    public Result<List<Course>> getCoursesByTeacherId(int userId){
        List<Course> courses = courseService.findTeachCourse(userId);
        if(courses==null){
            return new Result(1,"No courses found!");
        }
        return new Result<List<Course>>(0,"Query all teaching courses!",courses, (long) courses.size());
    }

    /**
     * Get course by ID
     * @param courseId course ID
     * @return course details
     */
    @RequestMapping("/getCourseById")
    public Result<Course> getCourseById(int courseId){
        Course course = courseService.findCourseById(courseId);
        if(course == null){
            return new Result<>(1,"Course not found!");
        }
        return new Result<>(0,"Query course successful!",course);
    }

    /**
     * Get course by share code
     * @param code share code
     * @return course details
     */
    @RequestMapping("/getCourseByShareCode")
    public Result<Course> getCourseByShareCode(String code){
        Course course = courseService.findCourseByCode(code);
        if(course == null){
            return new Result<>(1,"Course not found!");
        }
        return new Result<>(0,"Query course successful!",course);
    }

    /**
     * Search courses by keyword
     * @param str search keyword
     * @param userId teacher's user ID
     * @return list of courses
     */
    @RequestMapping("/searchCourses")
    public Result<List<Course>> searchCourses(String str, int userId){
        List<Course> courses = courseService.findByStr(str,userId);
        if(courses == null){
            return new Result(1,"No courses found!");
        }
        return new Result<List<Course>>(0,"All courses!",courses,(long)courses.size());
    }

    @RequestMapping("/getCoursesByTime")
    public Result<List<Course>> getCoursesByTime(String semester, String term, int teachUserId){
        List<Course> courses = courseService.findByTime(semester,term,teachUserId);
        return new Result<List<Course>>(0,"Query by semester successful",courses);
    }

    @RequestMapping("/getLearnCoursesByTime")
    public Result<List<Course>> getLearnCoursesByTime(String semester, String term, int learnUserId){
        return new Result<>(0,"Query by semester successful",courseService.findLearnCourseByTime(semester,term,learnUserId));
    }

    /**
     * Delete course
     * @param courseId course ID
     * @return result
     */
    @RequestMapping("/deleteCourse")
    public Result deleteCourse(int courseId){
        int re = courseService.deleteById(courseId);
        if(re == 1){
            return new Result(0,"Course deleted successfully!");
        }
        return new Result(1,"Failed to delete course!");
    }

    /**
     * Create course
     * @param name course name
     * @param introduce course description
     * @param semester semester
     * @param term term
     * @param userId teacher's user ID
     * @return result
     */
    @RequestMapping("/createCourse")
    public Result createCourse(String name, String introduce, String semester, String term, int userId){
        Course course = new Course(name,introduce,semester,term,userId);
        int result = courseService.addCourse(course);
        if(result == 1){
            return new Result(0,"Course created successfully!");
        }
        return new Result(1,"Failed to create course, please try again!");
    }

    /**
     * Update course
     * @param courseId course ID
     * @param name course name
     * @param introduce course description
     * @return result
     */
    @RequestMapping("/updateCourse")
    public Result updateCourse(int courseId, String name, String introduce){
        Course course = new Course();
        course.setCourse_id(courseId);
        course.setCourse_name(name);
        course.setIntroduce(introduce);
        int result = courseService.updateCourse(course);
        if(result == 1){
            return new Result(0,"Course updated successfully!");
        }
        return new Result(1,"Failed to update course!");
    }

    /**
     * Get courses by student ID
     * @param userId student's user ID
     * @return list of courses
     */
    @RequestMapping("/getCoursesByStudentId")
    public Result<List<Course>> getCoursesByStudentId(int userId) {
        if(userId!=0){
            List<Course> courses = courseService.findLearnCourse(userId);
            return new Result<>(0,"Query all enrolled courses!",courses);
        }
        return new Result<>(1,"Failed to query enrolled courses");
    }

    /**
     * Search enrolled courses by keyword
     * @param str search keyword
     * @param learnUserId student's user ID
     * @return list of courses
     */
    @RequestMapping("/searchEnrolledCourses")
    public Result<List<Course>> searchEnrolledCourses(String str, int learnUserId){
        return new Result<>(0,"Search courses!",courseService.findLearnCourseByStr(str,learnUserId));
    }

    /**
     * Get teacher info by course ID
     * @param courseId course ID
     * @return teacher info
     */
    @RequestMapping("/getTeacherByCourseId")
    public Result<User> getTeacherByCourseId(int courseId){
        return courseService.findTeacherByCourserId(courseId);
    }
}
