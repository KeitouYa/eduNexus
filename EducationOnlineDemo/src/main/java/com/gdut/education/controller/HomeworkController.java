package com.gdut.education.controller;

import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.vo.HomeworkStuSubmitInfo;
import com.gdut.education.pojo.vo.SubmitHomeworkSituationAll;
import com.gdut.education.result.Result;
import com.gdut.education.service.HomeworkService;
import com.gdut.education.utils.AboutSpringUtil;
import com.gdut.education.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname HomeworkController
 * @Description Homework management controller
 * @Author 吴明慧
 * @Date 2022/10/20 14:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/homework")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    /**
     * Get all homework by course ID
     */
    @RequestMapping("/getHomeworksByCourseId")
    public Result<List<Homework>> getHomeworksByCourseId(int userId, int courseId){
        List<Homework> homeworks = homeworkService.findReleaseHomework(userId,courseId);
        if(homeworks!=null){
            return new Result<>(0,"Query published homework!",homeworks);
        }
        return new Result<>(1,"Query failed, please try again!");
    }

    /**
     * Get homework by ID
     */
    @RequestMapping("/getHomeworkById")
    public Result<Homework> getHomeworkById(int homeworkId){
        Homework homework = homeworkService.findHomeworkById(homeworkId);
        if(homework != null){
            return new Result<>(0,"Query homework successful!",homework);
        }
        return new Result<>(1,"Homework not found!");
    }

    /**
     * Get submitted homework by student
     * @param userId teacher's user ID
     * @param courseId course ID
     * @param studentId student's user ID
     * @return list of submitted homework
     */
    @RequestMapping("/getStudentSubmittedHomework")
    public Result<List<HomeworkStuSubmitInfo>> getStudentSubmittedHomework(int userId, int courseId, int studentId){
        return homeworkService.findStudentSubmitHomework(userId,courseId,studentId);
    }

    /**
     * Get not submitted homework by student
     * @param userId teacher's user ID
     * @param courseId course ID
     * @param studentId student's user ID
     * @return list of not submitted homework
     */
    @RequestMapping("/getStudentNotSubmittedHomework")
    public Result<List<Homework>> getStudentNotSubmittedHomework(int userId, int courseId, int studentId){
        return homeworkService.findStudentNotSubmitHomework(userId,courseId,studentId);
    }

    /**
     * Delete homework
     * @return result
     */
    @RequestMapping("/deleteHomework")
    public Result deleteHomework(int homeworkId){
        int re = homeworkService.deleteHomework(homeworkId);
        if(re == 1){
            return new Result(0,"Homework deleted successfully!");
        }
        return new Result(1,"Failed to delete homework, please try again!");
    }

    /**
     * Get all homework submission status for a student
     * @param userId teacher's user ID
     * @param courseId course ID
     * @param studentId student's user ID
     * @return list of homework submission status
     */
    @RequestMapping("/getHomeworkSubmissionStatus")
    public Result<List<SubmitHomeworkSituationAll>> getHomeworkSubmissionStatus(int userId, int courseId, int studentId){
        return new Result<>(0,"Homework status",homeworkService.submitHomeworkSituationAll(userId,courseId,studentId));
    }

    /**
     * Search homework by keyword
     */
    @RequestMapping("/searchHomeworks")
    public Result<List<Homework>> searchHomeworks(String str, int courseId){
        return new Result<>(0,"Search homework",homeworkService.findHomeworkByStr(str,courseId));
    }


    /**
     * Create homework
     */
    @RequestMapping("/createHomework")
    public Result createHomework(int userId, int courseId, String title, String content, String deadline) throws Exception {
        Homework homework = new Homework();
        homework.setFk_user_id(userId);
        homework.setFk_course_id(courseId);
        homework.setTitle(title);
        homework.setContent(content);
        homework.setDeadline(DateUtils.getTim(deadline));
        // Check for duplicate title before adding
        List<Homework> homeworkList = homeworkService.findReleaseHomework(homework.getFk_user_id(),homework.getFk_course_id());
        for (Homework h:homeworkList) {
            if(AboutSpringUtil.idIsSpringEquals(h.getTitle(),homework.getTitle())){
                return new Result(1,"Homework title already exists, please use a different title!");
            }
        }
        int re = homeworkService.addHomework(homework);
        if(re == 1){
            return new Result(0,"Homework created successfully!");
        }
        return new Result(1,"Failed to create homework!");
    }
}
