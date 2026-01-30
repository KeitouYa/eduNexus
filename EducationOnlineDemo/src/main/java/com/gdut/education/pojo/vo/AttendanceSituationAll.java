package com.gdut.education.pojo.vo;

/**
 * @Classname AttendanceSituationAll
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/24 1:15
 * @Version 1.0
 */

/**
 * 所有的考勤情况 - 针对学生个人查看考勤
 */
public class AttendanceSituationAll {
    private int attendance_id;
    private String attendance_type;
    private String info;
    private int attendance_time; //考勤时长，单位min
    private String is_end;
    private int fk_user_id;
    private int fk_course_id;
    private String create_time;
    private String update_time;
    private String deadline;
    private int user_sign_id;
    private String sign_result;
    private String sign_time;
    private int student_id;
    public AttendanceSituationAll() {
    }

    public int getAttendance_id() {
        return attendance_id;
    }

    public void setAttendance_id(int attendance_id) {
        this.attendance_id = attendance_id;
    }

    public String getAttendance_type() {
        return attendance_type;
    }

    public void setAttendance_type(String attendance_type) {
        this.attendance_type = attendance_type;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public int getAttendance_time() {
        return attendance_time;
    }

    public void setAttendance_time(int attendance_time) {
        this.attendance_time = attendance_time;
    }

    public String getIs_end() {
        return is_end;
    }

    public void setIs_end(String is_end) {
        this.is_end = is_end;
    }

    public int getFk_user_id() {
        return fk_user_id;
    }

    public void setFk_user_id(int fk_user_id) {
        this.fk_user_id = fk_user_id;
    }

    public int getFk_course_id() {
        return fk_course_id;
    }

    public void setFk_course_id(int fk_course_id) {
        this.fk_course_id = fk_course_id;
    }

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
    }

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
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

    public String getSign_time() {
        return sign_time;
    }

    public void setSign_time(String sign_time) {
        this.sign_time = sign_time;
    }

    public int getStudent_id() {
        return student_id;
    }

    public void setStudent_id(int student_id) {
        this.student_id = student_id;
    }
}
