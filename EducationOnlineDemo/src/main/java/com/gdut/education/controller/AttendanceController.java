package com.gdut.education.controller;

import com.gdut.education.mapper.UserCourseMapper;
import com.gdut.education.pojo.Attendance;
import com.gdut.education.pojo.vo.AttendanceSituationAll;
import com.gdut.education.pojo.vo.CourseAttendanceSituationStatistic;
import com.gdut.education.result.Result;
import com.gdut.education.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname AttendanceController
 * @Description Attendance management controller
 * @Author 吴明慧
 * @Date 2022/10/21 9:11
 * @Version 1.0
 */
@RestController
@RequestMapping("/attendance")
public class AttendanceController {
    @Autowired
    private AttendanceService attendanceService;

    /**
     * Create attendance
     */
    @RequestMapping("/createAttendance")
    public Result createAttendance(String deadline, int userId, int courseId) throws Exception {
        int re = attendanceService.addAttendance(deadline, userId, courseId);
        if(re == 1){
            return new Result(0,"Attendance created successfully!");
        }
        return new Result(1,"Failed to create attendance!");
    }

    /**
     * Get active (not ended) attendance
     */
    @RequestMapping("/getActiveAttendance")
    public Result getActiveAttendance(){
        List<Attendance> attendances = attendanceService.findNotEndAttendance();
        if(attendances != null && attendances.size() == 1){
            return new Result(0,"Found one active attendance!",attendances);
        }
        return new Result(1,"All attendances have ended");
    }

    /**
     * Get attendances by course ID
     */
    @RequestMapping("/getAttendancesByCourseId")
    public Result<List<Attendance>> getAttendancesByCourseId(int userId, int courseId){
        List<Attendance> attendances = attendanceService.findAttendanceByFkId(userId, courseId);
        if(attendances == null){
            return new Result<>(1,"No data found!");
        }
        return new Result<List<Attendance>>(0,"Query all attendances", attendances);
    }

    /**
     * Get attendance by ID
     */
    @RequestMapping("/getAttendanceById")
    public Result<Attendance> getAttendanceById(int attendanceId){
        Attendance attendance = attendanceService.findAttendanceById(attendanceId);
        if(attendance == null){
            return new Result<>(1,"Attendance not found!");
        }
        return new Result<>(0,"Query attendance successful!", attendance);
    }

    /**
     * End attendance
     */
    @RequestMapping("/endAttendance")
    public Result endAttendance(int attendanceId){
        int re = attendanceService.endAttendance(attendanceId);
        if(re == 1){
            return new Result(0,"Attendance ended successfully!");
        }
        return new Result(1,"Failed to end attendance!");
    }

    /**
     * Delete attendance
     * @param attendanceId
     * @return
     */
    @RequestMapping("/deleteAttendance")
    public Result deleteAttendance(int attendanceId){
        int re = attendanceService.deleteAttendance(attendanceId);
        if(re==1){
            return new Result<>(0,"Attendance deleted successfully!");
        }
        return new Result(1,"Failed to delete attendance!");
    }

    /**
     * Get student sign situation
     */
    @RequestMapping("/getStudentSignSituation")
    public Result<List<AttendanceSituationAll>> getStudentSignSituation(int userId, int courseId, int studentId){
        List<AttendanceSituationAll> attendanceSituationAlls = attendanceService.findStudentSignSituation(userId,courseId,studentId);
        return new Result<>(0,"User attendance",attendanceSituationAlls);
    }

    /**
     * Get total attendance statistics
     */
    @RequestMapping("/getAttendanceStatistics")
    public Result<List<CourseAttendanceSituationStatistic>> getAttendanceStatistics(int courseId, int teacherId, String result){
        List<CourseAttendanceSituationStatistic> statistics = attendanceService.findAttendanceSituation(courseId,teacherId,result);
        return new Result<>(0,"Attendance statistics",statistics);
    }
}
