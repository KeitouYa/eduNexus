package com.gdut.education.service.impl;

import com.gdut.education.mapper.AttendanceMapper;
import com.gdut.education.mapper.UserSignMapper;
import com.gdut.education.pojo.Attendance;
import com.gdut.education.pojo.User;
import com.gdut.education.pojo.UserSign;
import com.gdut.education.pojo.vo.UserSignInfo;
import com.gdut.education.service.UserSignService;
import com.gdut.education.utils.AboutSpringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname UserSignServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 11:02
 * @Version 1.0
 */
@Service
public class UserSignServiceImpl implements UserSignService {
    @Autowired
    private UserSignMapper userSignMapper;
    @Autowired
    private AttendanceMapper attendanceMapper;

    @Override
    public List<UserSign> findUserSignNum(int attendance_id) {
        if(attendance_id != 0){
            return userSignMapper.selectUserSignNumByAttendanceId(attendance_id);
        }
        return null;
    }

    /**
     * 查询所有签到的学生
     * @param attendance_id
     * @return
     */
    @Override
    public List<UserSignInfo> findUserSign(int attendance_id) {
        if(attendance_id == 0 ){
            return null;
        }

        return  userSignMapper.selectByFkAttendanceID(attendance_id);
    }

    @Override
    public int updateUserSign(String sign_result, int user_sign_id) {
        if(user_sign_id == 0){
            return 0;
        }
        UserSign userSign = new UserSign();
        userSign.setUser_sign_id(user_sign_id);
        userSign.setSign_result(sign_result);
        return userSignMapper.updateSelective(userSign);
    }

    @Override
    public int addUserSign(String sign_result, int user_id, int attendance_id) {
        if (user_id==0||attendance_id==0){
            return 0;
        }
        UserSign userSign = new UserSign();
        userSign.setFk_user_id(user_id);
        userSign.setFk_attendance_id(attendance_id);
        userSign.setSign_result(sign_result);
//        System.out.println(userSign);
        return userSignMapper.insertSelective(userSign);
    }

    @Override
    public int studentSign(String info, int student_id,int attendance_id) {
        // Query attendance by ID and verify sign code
        Attendance attendance = attendanceMapper.selectById(attendance_id);
        if(attendance!=null && AboutSpringUtil.idIsSpringEquals(info,attendance.getInfo())){
           return addUserSign("present",student_id,attendance_id);
        }
        return 0;
    }

    @Override
    public int studentSignAuto(int student_id, int attendance_id) {
        return addUserSign("absent",student_id,attendance_id);
    }

    @Override
    public UserSign checkUserSigned(int user_id, int attendance_id) {
        if(user_id == 0 || attendance_id == 0){
            return null;
        }
        return userSignMapper.selectByUserIdAndAttendanceId(user_id, attendance_id);
    }
}
