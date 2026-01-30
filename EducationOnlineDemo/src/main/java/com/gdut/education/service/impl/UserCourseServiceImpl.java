package com.gdut.education.service.impl;

import com.gdut.education.mapper.CourseMapper;
import com.gdut.education.mapper.UserCourseMapper;
import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.UserCourse;
import com.gdut.education.pojo.vo.UsersInCourseInfo;
import com.gdut.education.result.Result;
import com.gdut.education.service.UserCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname UserCourseServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 11:00
 * @Version 1.0
 */
@Service
public class UserCourseServiceImpl implements UserCourseService {
    @Autowired
    private UserCourseMapper userCourseMapper;
    @Autowired
    private CourseMapper courseMapper;
    /**
     * User join course
     * @param fk_user_id
     * @param course_code
     * @return
     */
    @Override
    public Result joinCourse(int fk_user_id, String course_code) {
        // Query course by code
        Course course = courseMapper.selectByCourseCode(course_code);
        if(course == null){
            return new Result(1,"Course not found, please check the code!");
        }else{
            UserCourse userCourse = new UserCourse();
            userCourse.setFk_user_id(fk_user_id);
            userCourse.setFk_course_id(course.getCourse_id());
            // Join course
            int re = userCourseMapper.insertSelective(userCourse);
            if(re==1){
                return new Result(0,"Successfully joined course!");
            }
        }
        return new Result(1,"Failed to join course!");
    }

    /**
     * Get all members in course
     * @param course_id
     * @return
     */
    @Override
    public List<UsersInCourseInfo> selectUserInCourseByCourseId(int course_id) {
        return userCourseMapper.selectUserInCourseByCourseId(course_id);
    }

    /**
     * Quit course
     * @param user_id
     * @param course_id
     * @return
     */
    @Override
    public int deleteUserFormCourse(int user_id, int course_id) {
        if(user_id ==0 | course_id ==0){
            return -1;
        }
        return userCourseMapper.deleteByStuId(user_id,course_id);
    }

    /**
     * Get courses by user ID
     * @param user_id
     * @return
     */
    @Override
    public List<Course> getCoursesByUserId(int user_id) {
        return courseMapper.selectByUserId(user_id);
    }
}
