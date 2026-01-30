package com.gdut.education.controller;

import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.vo.UserSubmitHomeworkInCourseInfo;
import com.gdut.education.result.Result;
import com.gdut.education.service.SubmitHomeworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname SubmitHomeworkController
 * @Description Submit homework management controller
 * @Author 吴明慧
 * @Date 2022/10/20 15:51
 * @Version 1.0
 */
@RestController
@RequestMapping("/submitHomework")
public class SubmitHomeworkController {
    @Autowired
    private SubmitHomeworkService submitHomeworkService;

    /**
     * Get submissions by homework ID
     */
    @RequestMapping("/getSubmitsByHomeworkId")
    public Result<List<UserSubmitHomeworkInCourseInfo>> getSubmitsByHomeworkId(int homeworkId){
        List<UserSubmitHomeworkInCourseInfo> infos = submitHomeworkService.findByHomeworkId(homeworkId);
        if(infos!=null){
            return new Result<>(0,"Query homework submissions",infos,(long)infos.size());
        }
        return new Result<>(1,"Failed to query submissions, please try again!");
    }

    /**
     * Get submission by homework ID and user ID
     */
    @RequestMapping("/getSubmitByHomeworkIdAndUserId")
    public Result<SubmitHomework> getSubmitByHomeworkIdAndUserId(int homeworkId, int userId){
        SubmitHomework submission = submitHomeworkService.findByHomeworkIdAndUserId(homeworkId, userId);
        if(submission != null){
            return new Result<>(0,"Query submission successful", submission);
        }
        return new Result<>(1,"Submission not found");
    }

    /**
     * Grade homework
     */
    @RequestMapping("/gradeHomework")
    public Result gradeHomework(int submitHomeworkId, String comments, String grade){
        int re = submitHomeworkService.addGradeInSubmitHomework(submitHomeworkId,comments,grade);
        if(re == 1){
            return new Result(0,"Homework graded successfully!");
        }
        return new Result(1,"Failed to grade homework!");
    }

    /**
     * Submit homework
     */
    @RequestMapping("/submit")
    public Result submit(int userId, int homeworkId, String note){
        SubmitHomework submitHomework = new SubmitHomework();
        submitHomework.setFk_homework_id(homeworkId);
        submitHomework.setFk_user_id(userId);
        submitHomework.setNote(note);
        Result re = submitHomeworkService.addSubmitHomework(submitHomework);
        return re;
    }

    /**
     * Update submission
     */
    @RequestMapping("/updateSubmit")
    public Result updateSubmit(int submitHomeworkId, String note, String path, String name){
        SubmitHomework submitHomework = new SubmitHomework();
        submitHomework.setSubmit_homework_id(submitHomeworkId);
        submitHomework.setNote(note);
        submitHomework.setSubmit_path(path);
        submitHomework.setSubmit_name(name);
        int re = submitHomeworkService.updateHadSubmitHomework(submitHomework);
        if(re == 1){
            return new Result(0,"Submission updated successfully!");
        }
        return new Result(1,"Failed to update submission!");
    }
}
