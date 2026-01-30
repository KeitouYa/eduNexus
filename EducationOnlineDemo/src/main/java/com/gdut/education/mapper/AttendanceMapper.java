package com.gdut.education.mapper;

import com.gdut.education.pojo.Attendance;

import com.gdut.education.pojo.vo.AttendanceSituationAll;
import com.gdut.education.pojo.vo.CourseAttendanceSituationStatistic;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * @Classname AttendanceMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:34
 * @Version 1.0
 */
@Mapper
public interface AttendanceMapper {
    //插入考勤
    int insertSelective(Attendance attendance);

    List<Attendance> selectNotEnd(String is_end);

    //根据外键查询所有考勤
    List<Attendance> selectByFkId(int user_id,int course_id);

    Attendance selectById(int attendance_id);

    int deleteById(int attendance_id);

    //查询某个用户的考勤信息用attendance_situation_all
    List<AttendanceSituationAll> selectStudentSignSituation(int user_id,int course_id,int student_id);


    List<CourseAttendanceSituationStatistic> selectAttendanceSituation(int course_id, int teacher_id, String sign_result);

    // Update is_end status
    int updateIsEnd(int attendance_id, String is_end);

}
