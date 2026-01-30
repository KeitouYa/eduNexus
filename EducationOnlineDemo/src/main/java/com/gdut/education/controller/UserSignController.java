package com.gdut.education.controller;

import com.gdut.education.pojo.UserSign;
import com.gdut.education.pojo.vo.UserSignInfo;
import com.gdut.education.result.Result;
import com.gdut.education.service.UserSignService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname UserSignController
 * @Description User sign-in management controller
 * @Author 吴明慧
 * @Date 2022/10/21 10:09
 * @Version 1.0
 */
@RestController
@RequestMapping("/userSign")
public class UserSignController {
    @Autowired
    private UserSignService userSignService;

    /**
     * Get sign-in count for attendance
     */
    @RequestMapping("/getSignCount")
    public Result getSignCount(int attendanceId){
        List<UserSign> userSigns = userSignService.findUserSignNum(attendanceId);
        if(userSigns !=null){
            return new Result(0,"",(long)userSigns.size());
        }
        return new Result(0,"",0);
    }

    /**
     * Get all sign-in records by attendance ID
     * @param attendanceId
     * @return
     */
    @RequestMapping("/getSignsByAttendanceId")
    public Result<List<UserSignInfo>> getSignsByAttendanceId(int attendanceId){
        List<UserSignInfo> userSignInfos = userSignService.findUserSign(attendanceId);
        return new Result<>(0,"Sign-in records!",userSignInfos);
    }

    /**
     * Check if user has signed
     */
    @RequestMapping("/checkUserSigned")
    public Result<UserSign> checkUserSigned(int userId, int attendanceId){
        UserSign userSign = userSignService.checkUserSigned(userId, attendanceId);
        if(userSign != null){
            return new Result<>(0,"User has signed", userSign);
        }
        return new Result<>(1,"User has not signed");
    }

    /**
     * Update user sign status
     */
    @RequestMapping("/updateUserSign")
    public Result updateUserSign(String result, int userSignId){
        int re = userSignService.updateUserSign(result,userSignId);
        return re==1 ? new Result<>(0,"Updated successfully"):new Result(1,"Update failed");
    }

    /**
     * Add user sign (by teacher)
     */
    @RequestMapping("/addUserSign")
    public Result addUserSign(String result, int userId, int attendanceId){
        int re = userSignService.addUserSign(result,userId,attendanceId);
        if(re == 1){
            return new Result(0,"Signed in successfully!");
        }
        return new Result(1,"Sign-in failed!");
    }

    /**
     * Student sign in with code
     * @param info sign code
     * @param studentId
     * @param attendanceId
     * @return
     */
    @RequestMapping("/sign")
    public Result sign(String info, int studentId, int attendanceId) {
        int re = userSignService.studentSign(info,studentId,attendanceId);
        if(re == 1){
            return new Result(0,"Signed in successfully!");
        }
        return new Result(1,"Invalid sign code!");
    }

    /**
     * Auto sign-in
     * @param studentId
     * @param attendanceId
     * @return
     */
    @RequestMapping("/autoSign")
    public Result autoSign(int studentId, int attendanceId){
        int re = userSignService.studentSignAuto(studentId,attendanceId);
        if(re == 1){
            return new Result(0,"Auto sign-in successful!");
        }
        return new Result(1,"Auto sign-in failed!");
    }
}
