package com.gdut.education.service;

import com.gdut.education.pojo.Attendance;
import com.gdut.education.pojo.vo.AttendanceSituationAll;
import com.gdut.education.pojo.vo.CourseAttendanceSituationStatistic;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname AttendanceService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:58
 * @Version 1.0
 */
public interface AttendanceService {
    /**
     * Create attendance
     * @param deadline  deadline
     * @param user_id   creator
     * @param course_id course ID
     * @return
     */
    int addAttendance(String deadline,int user_id, int course_id) throws Exception;

    /**
     * Get active (not ended) attendance
     */
    List<Attendance> findNotEndAttendance();

    List<Attendance> findAttendanceByFkId(int user_id,int course_id);

    // Get attendance by ID
    Attendance findAttendanceById(int attendance_id);

    // End attendance
    int endAttendance(int attendance_id);

    List<AttendanceSituationAll> findStudentSignSituation(int user_id,int course_id,int student_id);

    int deleteAttendance(int attendance_id);

    List<CourseAttendanceSituationStatistic> findAttendanceSituation(int course_id, int teacher_id, String sign_result);
}
