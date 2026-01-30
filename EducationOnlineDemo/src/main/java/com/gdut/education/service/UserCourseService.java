package com.gdut.education.service;

import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import com.gdut.education.pojo.vo.UsersInCourseInfo;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname UserCourseService
 * @Description User-Course relationship service
 * @Author 吴明慧
 * @Date 2022/9/28 10:58
 * @Version 1.0
 */
public interface UserCourseService {
    // User join course
    Result joinCourse(int fk_user_id, String course_code);

    /**
     * Get users in course
     */
    List<UsersInCourseInfo> selectUserInCourseByCourseId(int course_id);

    /**
     * Quit course
     */
    int deleteUserFormCourse(int user_id,int course_id);

    /**
     * Get courses by user ID
     */
    List<Course> getCoursesByUserId(int user_id);
}
