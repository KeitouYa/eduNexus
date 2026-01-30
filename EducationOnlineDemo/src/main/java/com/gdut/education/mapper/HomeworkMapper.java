package com.gdut.education.mapper;

import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.vo.HomeworkStuSubmitInfo;
import com.gdut.education.pojo.vo.SubmitHomeworkSituationAll;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname HomeworkMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:33
 * @Version 1.0
 */
@Mapper
public interface HomeworkMapper {
    //----------增加---------
    /**
     * 选择性增加
     */
    int insertSelective(Homework homework);

    //---------删除----------
    /**
     * 根据homework_id删除
     */
    int deleteById(int homework_id);

    //--------查询-----------
    /**
     * 查询所有-有限制; 在某个用户的某个课程内查询所有-观察是否有作业
     */
    List<Homework> findAll(int user_id,int course_id);

    /**
     * 模糊查询
     */
    List<Homework> selectByStr(String str,int course_id);

    /**
     *未提交
     */

    List<Homework> selectStudentNotSubmit(int user_id,int course_id,int student_id);
    List<HomeworkStuSubmitInfo> selectStudentSubmit(int user_id,int course_id,int student_id);
    //-------更新------------
    List<SubmitHomeworkSituationAll> submitHomeworkSituationAll(int user_id,int course_id,int student_id);

    // Get homework by ID
    Homework selectById(int homework_id);

}
