package com.gdut.education.service;

import com.gdut.education.pojo.UserSign;
import com.gdut.education.pojo.vo.UserSignInfo;

import java.util.List;

/**
 * @Classname UserSignService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:59
 * @Version 1.0
 */
public interface UserSignService {
    List<UserSign> findUserSignNum(int attendance_id);

    List<UserSignInfo> findUserSign(int attendance_id);

    int updateUserSign(String sign_result,int user_sign_id);

    int addUserSign(String sign_result,int user_id,int attendance_id);

    // User sign in
    int studentSign(String info, int student_id,int attendance_id);
    int studentSignAuto(int student_id,int attendance_id);

    // Check if user has signed
    UserSign checkUserSigned(int user_id, int attendance_id);
}
