package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname UserSign
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:29
 * @Version 1.0
 */
public class UserSign {
    @JsonProperty("id")
    private int user_sign_id;
    @JsonProperty("result")
    private String sign_result;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("attendanceId")
    private int fk_attendance_id;
    @JsonProperty("updateTime")
    private String update_time;

    @Override
    public String toString() {
        return "UserSign{" +
                "user_sign_id=" + user_sign_id +
                ", sign_result='" + sign_result + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_attendance_id=" + fk_attendance_id +
                ", update_time='" + update_time + '\'' +
                '}';
    }

    public int getUser_sign_id() {
        return user_sign_id;
    }

    public void setUser_sign_id(int user_sign_id) {
        this.user_sign_id = user_sign_id;
    }

    public String getSign_result() {
        return sign_result;
    }

    public void setSign_result(String sign_result) {
        this.sign_result = sign_result;
    }

    public int getFk_user_id() {
        return fk_user_id;
    }

    public void setFk_user_id(int fk_user_id) {
        this.fk_user_id = fk_user_id;
    }

    public int getFk_attendance_id() {
        return fk_attendance_id;
    }

    public void setFk_attendance_id(int fk_attendance_id) {
        this.fk_attendance_id = fk_attendance_id;
    }

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }
}
