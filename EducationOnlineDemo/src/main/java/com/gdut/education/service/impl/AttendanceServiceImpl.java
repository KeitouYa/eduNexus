package com.gdut.education.service.impl;

import com.gdut.education.mapper.AttendanceMapper;
import com.gdut.education.pojo.Attendance;
import com.gdut.education.pojo.vo.AttendanceSituationAll;
import com.gdut.education.pojo.vo.CourseAttendanceSituationStatistic;
import com.gdut.education.result.Result;
import com.gdut.education.service.AttendanceService;
import com.gdut.education.utils.AboutSpringUtil;
import com.gdut.education.utils.DateUtils;
import com.gdut.education.utils.GetRandomNum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @Classname AttendanceServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 11:02
 * @Version 1.0
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {
    @Autowired
    private AttendanceMapper attendanceMapper;

    /**
     * 添加考勤
     * @param user_id
     * @param course_id
     * @param deadline
     * @return
     */
    @Override
    public int addAttendance( String deadline,int user_id, int course_id) throws Exception {
        if(user_id == 0 || course_id == 0){
            return 0;
        }
        //获取的时间deadline - 转换格式
        String date_deadline = DateUtils.getTim(deadline);
        //设置随机数字
        String info = GetRandomNum.getRandom();
        //设置数据
        Attendance attendance = new Attendance();
        attendance.setInfo(info);
        attendance.setFk_user_id(user_id);
        attendance.setFk_course_id(course_id);
        attendance.setDeadline(date_deadline);
        int re = attendanceMapper.insertSelective(attendance);

        /**
         * 这一段算是废了，不搞倒计时了
         */
//        if(re == 1){
//            //插入成功后，查询获取创建时间的时间戳,根据is_end查询
//            List<Attendance> attendance1 = attendanceMapper.selectNotEnd("0");
//            //将String转换成Date格式
//            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//            Date date = null;
//            try {
//                date = simpleDateFormat.parse(attendance1.get(0).getCreate_time());
//            } catch (ParseException e) {
//                e.printStackTrace();
//            }
////                    System.out.println("时间戳："+date.getTime());
////                    System.out.println(date.getTime());
//            return new Result(0,"发布成功，获取考勤信息和创建时间的时间戳！", attendance1.get(0), date.getTime());
//
        return re;
    }

    /**
     * 查询当前未结束的考勤
     * @return
     */
    @Override
    public List<Attendance> findNotEndAttendance() {
        return attendanceMapper.selectNotEnd("0");
    }

    /**
     * 查询所教考勤
     * @param user_id
     * @param course_id
     * @return
     */
    @Override
    public List<Attendance> findAttendanceByFkId(int user_id, int course_id) {
        if(user_id ==0 || course_id==0){
            return null;
        }
        List<Attendance> attendances = attendanceMapper.selectByFkId(user_id,course_id);
        if(attendances != null){
            Collections.sort(attendances,(a, b)->{
                return DateUtils.getTimeNum(b.getCreate_time()) - DateUtils.getTimeNum(a.getCreate_time());
            });
            System.out.println(attendances);
        }
        //按照创建时间排序
        return attendances;
    }

    @Override
    public List<AttendanceSituationAll> findStudentSignSituation(int user_id, int course_id, int student_id) {
        List<AttendanceSituationAll> alls = attendanceMapper.selectStudentSignSituation(user_id,course_id,student_id);
        //按照发布时间牌序
        if(alls != null){
            Collections.sort(alls,(a, b)->{
                return DateUtils.getTimeNum(b.getCreate_time()) - DateUtils.getTimeNum(a.getCreate_time());
            }); //按照发布时间排序
//            System.out.println(alls);
        }
//        //数据检查-之后再搞
//        for (AttendanceSituationAll a:alls) {
//            if(DateUtils.getTimeNum(a.getDeadline()) < new Date().getTime()/1000){
//                if(a.getSign_result() == null || a.getUser_sign_id() == 0 ){
//                    a.setSign_result("旷课");
//                }
//                //调用方法添加
//            }
//        }.
        return alls;
    }

    /**
     * Delete attendance
     * @param attendance_id
     * @return
     */
    @Override
    public int deleteAttendance(int attendance_id) {
        if(attendance_id ==0){
            return 0;
        }
        return attendanceMapper.deleteById(attendance_id);
    }

    /**
     * Get attendance by ID
     * @param attendance_id
     * @return
     */
    @Override
    public Attendance findAttendanceById(int attendance_id) {
        if(attendance_id == 0){
            return null;
        }
        return attendanceMapper.selectById(attendance_id);
    }

    /**
     * End attendance
     * @param attendance_id
     * @return
     */
    @Override
    public int endAttendance(int attendance_id) {
        if(attendance_id == 0){
            return 0;
        }
        return attendanceMapper.updateIsEnd(attendance_id, "1");
    }

    @Override
    public List<CourseAttendanceSituationStatistic> findAttendanceSituation(int course_id, int teacher_id, String sign_result) {
        List<CourseAttendanceSituationStatistic> alls = attendanceMapper.selectAttendanceSituation(course_id,teacher_id,sign_result);
        //查询课程内的所有考勤
        List<Attendance> attendances = attendanceMapper.selectByFkId(teacher_id,course_id);
        int flag = 1;
        for (Attendance a:attendances) {
            flag = 1;
            for (CourseAttendanceSituationStatistic b:alls) {
                if(a.getAttendance_id() == b.getAttendance_id()){
                    flag = 0;
                }
            }
            if(flag == 1){
                //a不在alls内
                CourseAttendanceSituationStatistic statistic = new CourseAttendanceSituationStatistic();
                statistic.setAttendance_id(a.getAttendance_id());
                statistic.setCreate_time(a.getCreate_time());
                statistic.setSign_result(sign_result);
                statistic.setRate(0);
                statistic.setCourse_id(course_id);
                statistic.setTeacher_id(teacher_id);
                alls.add(statistic);
            }
        }

        return alls;
    }


}
