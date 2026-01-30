package com.gdut.education.service.impl;

import com.gdut.education.mapper.CourseMapper;
import com.gdut.education.pojo.Course;
import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;
import com.gdut.education.service.CourseService;
import com.gdut.education.utils.AboutSpringUtil;
import com.gdut.education.utils.ShareCodeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname CourseServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:59
 * @Version 1.0
 */
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;
    /**
     * 查询所教授的课程
     * @param user_id
     * @return
     */
    @Override
    public List<Course> findTeachCourse(int user_id) {
        return courseMapper.findByFkUserID(user_id);
    }

    @Override
    public List<Course> findLearnCourse(int user_id) {
        return courseMapper.selectByUserId(user_id);
    }

    /**
     * 模糊查询
     * @param str
     * @return
     */
    @Override
    public List<Course> findByStr(String str, int user_id) {
        return courseMapper.findByStr(str,user_id);
    }

    @Override
    public List<Course> findLearnCourseByStr(String str, int learn_user_id) {
        return courseMapper.studentSelectByStr(str,learn_user_id);
    }

    @Override
    public List<Course> findByTime(String semester, String term, int teach_user_id) {
        if(AboutSpringUtil.idIsSpringEquals("不限",term)){
            return  courseMapper.findBySemester(semester,teach_user_id);
        }
        return courseMapper.findByTime(semester,term,teach_user_id);
    }

    @Override
    public List<Course> findLearnCourseByTime(String semester, String term, int learn_user_id) {
        if(AboutSpringUtil.idIsSpringEquals("不限",term)){
            return  courseMapper.studentSelectBySemester(semester,learn_user_id);
        }
        return courseMapper.studentSelectByTime(semester,term,learn_user_id);
    }

    /**
     * 删除课程
     * @param course_id
     * @return
     */
    @Override
    public int deleteById(int course_id) {
        return courseMapper.deleteCourseById(course_id);
    }

    /**
     * 创建课程
     * @param course
     * @return
     */
    @Override
    public int addCourse(Course course) {
        //先插入，再修改
        if(course.getCourse_name()==null|course.getFk_user_id()==0){
            return 0;
        }
        //插入，课程码数据为空
        int re1 = courseMapper.insertSelective(course);
        //遍历查询课程码为空的课程列表
        List<Integer> courseIds = courseMapper.selectNoCourseCode(course.getFk_user_id());
        //修改信息
        for (int id: courseIds) {
            //获取验证码（只用课程ID生成6位编码）
            String code = ShareCodeUtils.idToCode((long)id);
            //根据id更新
            if(courseMapper.updateByPrimaryKeyCourseId(code,id) != 1){
                return 0;
            }
        }
        return 1;
    }

    /**
     * Get teacher info by course ID
     * @param course_id
     * @return
     */
    @Override
    public Result<User> findTeacherByCourserId(int course_id) {
        User user = courseMapper.selectTeacherByCourserId(course_id);
        return new Result<>(0,"Query course teacher",user);
    }

    /**
     * Get course by ID
     * @param course_id
     * @return
     */
    @Override
    public Course findCourseById(int course_id) {
        return courseMapper.selectById(course_id);
    }

    /**
     * Get course by share code
     * @param code
     * @return
     */
    @Override
    public Course findCourseByCode(String code) {
        return courseMapper.selectByCourseCode(code);
    }

    /**
     * Update course
     * @param course
     * @return
     */
    @Override
    public int updateCourse(Course course) {
        return courseMapper.updateByPrimaryNoFkUserId(course);
    }


}
