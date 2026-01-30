package com.gdut.education.service;

import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname CourseService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:57
 * @Version 1.0
 */
public interface CourseService {
  List<Course> findTeachCourse(int user_id);
  List<Course> findLearnCourse(int user_id);

  List<Course> findByStr(String str,int user_id);
  List<Course> findLearnCourseByStr(String str,int learn_user_id);
  List<Course> findByTime(String semester, String term ,int teach_user_id);
  List<Course> findLearnCourseByTime(String semester, String term ,int learn_user_id);

  int deleteById(int course_id);

  // Add course
  int addCourse(Course course);

  // Get course by ID
  Course findCourseById(int course_id);

  // Get course by share code
  Course findCourseByCode(String code);

  // Update course
  int updateCourse(Course course);

  Result<User> findTeacherByCourserId(int course_id);
}
