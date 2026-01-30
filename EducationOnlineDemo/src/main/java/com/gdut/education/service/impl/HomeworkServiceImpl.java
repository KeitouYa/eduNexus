package com.gdut.education.service.impl;

import com.gdut.education.mapper.HomeworkMapper;
import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.vo.HomeworkStuSubmitInfo;
import com.gdut.education.pojo.vo.SubmitHomeworkSituationAll;
import com.gdut.education.result.Result;
import com.gdut.education.service.HomeworkService;
import com.gdut.education.utils.DateUtils;
import org.assertj.core.error.ShouldBeWritable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.xml.crypto.Data;
import java.util.Collections;
import java.util.List;

/**
 * @Classname HomeworkService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 11:00
 * @Version 1.0
 */
@Service
public class HomeworkServiceImpl implements HomeworkService {
    @Autowired
    private HomeworkMapper homeworkMapper;
    /**
     * 添加作业
     * @param homework
     * @return
     */
    @Override
    public int addHomework(Homework homework) {
        if(homework.getFk_user_id() == 0 | homework.getFk_user_id() ==0 ){
            return -1;
        }
        return homeworkMapper.insertSelective(homework);
    }

    @Override
    public List<Homework> findReleaseHomework(int user_id, int course_id){
        List<Homework> homeworks =  homeworkMapper.findAll(user_id,course_id);
        if(homeworks!=null){
            //按照create_time排序
            Collections.sort(homeworks,(a,b)->{
                return DateUtils.getTimeNum(b.getCreate_time()) - DateUtils.getTimeNum(a.getCreate_time());
            });
        }
        return homeworks;
    }

    @Override
    public int deleteHomework(int homework_id) {
        if(homework_id == 0){
            return 0;
        }
        return homeworkMapper.deleteById(homework_id);
    }

    @Override
    public Result<List<Homework>> findStudentNotSubmitHomework(int user_id, int course_id, int student_id) {
        List<Homework> homeworks = homeworkMapper.selectStudentNotSubmit(user_id,course_id,student_id);
        return new Result<>(0,"Not submitted homework",homeworks);
    }

    @Override
    public Result<List<HomeworkStuSubmitInfo>> findStudentSubmitHomework(int user_id, int course_id, int student_id) {

        return new Result<>(0,"Submitted homework",homeworkMapper.selectStudentSubmit(user_id,course_id,student_id));
    }

    @Override
    public Homework findHomeworkById(int homework_id) {
        return homeworkMapper.selectById(homework_id);
    }

    @Override
    public List<SubmitHomeworkSituationAll> submitHomeworkSituationAll(int user_id, int course_id, int student_id) {
        List<SubmitHomeworkSituationAll> homeworkSituationAlls = homeworkMapper.submitHomeworkSituationAll(user_id,course_id,student_id);
        for (SubmitHomeworkSituationAll h:homeworkSituationAlls) {
            if(h.getSubmit_homework_id() == 0 ){
                h.setGrade(String.valueOf(0));
            }
        }
        return homeworkSituationAlls;
    }

    @Override
    public List<Homework> findHomeworkByStr(String str, int course_id) {
        return homeworkMapper.selectByStr(str,course_id);
    }
}
