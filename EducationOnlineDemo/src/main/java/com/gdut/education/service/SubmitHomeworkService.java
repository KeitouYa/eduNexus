package com.gdut.education.service;

import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.vo.UserSubmitHomeworkInCourseInfo;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname SubmitHomeworkService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:58
 * @Version 1.0
 */
public interface SubmitHomeworkService {
    List<UserSubmitHomeworkInCourseInfo> findByHomeworkId(int homework_id);
    int addGradeInSubmitHomework(int submit_homework_id,String comments,String grade);

    int updateHadSubmitHomework(SubmitHomework submitHomework);

    Result addSubmitHomework(SubmitHomework submitHomework);

    // Get submission by homework ID and user ID
    SubmitHomework findByHomeworkIdAndUserId(int homework_id, int user_id);
}
