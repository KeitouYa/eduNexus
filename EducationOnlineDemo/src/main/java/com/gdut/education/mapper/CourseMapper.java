package com.gdut.education.mapper;

import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname CourserMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:32
 * @Version 1.0
 */
@Mapper
public interface CourseMapper {

    //-------------增加------------
    //选择性插入课程
    //创建课程只能由教师创建，只要创建课程就会有该创建人--选择性插入时，需要插入创建人id

    /**
     * 创建课程
     * @param course
     * @return
     */
    int insertSelective(Course course);

    //*************查询****************

    /**
     * 根据user_id查询 user-教授-课程 - 查询我教的
     * @param user_id 教授人id
     * @return
     */
    List<Course> findByFkUserID(int user_id);

    List<Course> selectByUserId(int user_id);

    /**
     * 查询我学的
     * @param user_id
     * @return
     */
    List<Course> selectLearnCourseByUserID(int user_id);

    /**
     * 模糊查询
     * @param str
     * @param user_id
     * @return
     */
    List<Course> findByStr(String str, int user_id);

    /**
     * 根据学期，学年查询
     * @param semester
     * @param term
     * @return
     */
    List<Course> findByTime(String semester,String term,int teach_user_id);
    /**
     * 根据学年查询课程，学期不限制
     * @param semester
     * @return
     */
    List<Course> findBySemester(String semester,int teach_user_id);

    /**
     * 以下查询所学习课程
     */
    List<Course> studentSelectByTime(String semester,String term,int learn_user_id);
    List<Course> studentSelectBySemester(String semester,int learn_user_id);

    /**
     * 模糊查询
     */
    List<Course> studentSelectByStr(String str,int learn_user_id);

    /**
     * 在user_id下，查询没有课程码的课程
     * @return
     */
    List<Integer> selectNoCourseCode(int user_id);

    /**
     * 根据课程码查询课程
     */
    Course selectByCourseCode(String code);


    //---------------删除-----------------
    /**
     * 删除课程——根据id删除课程
     */
    int deleteCourseById(int course_id);

    //--------------修改--------------
    int updateByPrimaryKeyCourseId(String code, int course_id);

    int updateByPrimaryNoFkUserId(Course course);

    //根据课程id获取负责人信息
    User selectTeacherByCourserId(int course_id);

    // Get course by ID
    Course selectById(int course_id);

}
