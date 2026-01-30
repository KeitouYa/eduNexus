package com.gdut.education.service;

import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.vo.HomeworkStuSubmitInfo;
import com.gdut.education.pojo.vo.SubmitHomeworkSituationAll;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname HomeworkService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:58
 * @Version 1.0
 */
public interface HomeworkService {
    int addHomework(Homework homework);

    List<Homework> findReleaseHomework(int user_id,int course_id);

    int deleteHomework(int homework_id);

    // Get homework by ID
    Homework findHomeworkById(int homework_id);

    Result<List<Homework>> findStudentNotSubmitHomework(int user_id, int course_id, int student_id);

    Result<List<HomeworkStuSubmitInfo>> findStudentSubmitHomework(int user_id, int course_id, int student_id);

    List<SubmitHomeworkSituationAll> submitHomeworkSituationAll(int user_id, int course_id, int student_id);

    List<Homework> findHomeworkByStr(String str,int course_id);
}
