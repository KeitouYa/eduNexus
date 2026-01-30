package com.gdut.education.mapper;

import com.gdut.education.pojo.User;
import com.gdut.education.pojo.UserCourse;
import com.gdut.education.pojo.UserSign;
import com.gdut.education.pojo.vo.UsersInCourseInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname UserCourseMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:32
 * @Version 1.0
 */
@Mapper
public interface UserCourseMapper {
    /**
     * 某同学加入某一课程
     * @return
     */
    int insertSelective(UserCourse userCourse);

    /**
     * 删除某一课程中的某同学
     * @param user_id
     * @param course_id
     * @return
     */
    int deleteByStuId(int user_id,int course_id);

    /**
     * 查询课程内用户信息
     */
    List<UsersInCourseInfo> selectUserInCourseByCourseId(int course_id);



}
