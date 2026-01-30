package com.gdut.education.service.impl;

import com.gdut.education.mapper.SubmitHomeworkMapper;
import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.vo.UserSubmitHomeworkInCourseInfo;
import com.gdut.education.result.Result;
import com.gdut.education.service.SubmitHomeworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname SubmitHomeworkServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 11:01
 * @Version 1.0
 */
@Service
public class SubmitHomeworkServiceImpl implements SubmitHomeworkService {
    @Autowired
    private SubmitHomeworkMapper submitHomeworkMapper;
    @Override
    public List<UserSubmitHomeworkInCourseInfo> findByHomeworkId(int homework_id) {
        return submitHomeworkMapper.selectByHomeworkId(homework_id);
    }

    /**
     * Add teacher comments and grade
     * @param submit_homework_id
     * @param comments
     * @param grade
     * @return
     */
    @Override
    public int addGradeInSubmitHomework(int submit_homework_id, String comments, String grade) {
        if(submit_homework_id == 0){
            return -1;
        }
        SubmitHomework submitHomework = new SubmitHomework();
        submitHomework.setSubmit_homework_id(submit_homework_id);
        submitHomework.setComments(comments);
        submitHomework.setGrade(grade);
        return submitHomeworkMapper.updateSelective(submitHomework);
    }

    @Override
    public int updateHadSubmitHomework(SubmitHomework submitHomework) {
        return submitHomeworkMapper.updateSelective(submitHomework);
    }

    @Override
    public Result addSubmitHomework(SubmitHomework submitHomework) {
        int re = submitHomeworkMapper.insertSubmitHomework(submitHomework);
        if(re == 1){
            return new Result(0,"Homework submitted successfully",submitHomework);
        }
        return new Result(1,"Failed to submit homework!");
    }

    @Override
    public SubmitHomework findByHomeworkIdAndUserId(int homework_id, int user_id) {
        return submitHomeworkMapper.selectByHomeworkIdAndUserId(homework_id, user_id);
    }
}
