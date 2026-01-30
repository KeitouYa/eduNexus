package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname Attendance
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:26
 * @Version 1.0
 */
public class Attendance {
    @JsonProperty("id")
    private int attendance_id;
    @JsonProperty("type")
    private String attendance_type;
    private String info;
    @JsonProperty("time")
    private int attendance_time; //考勤时长，单位min
    @JsonProperty("isEnd")
    private String is_end;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("courseId")
    private int fk_course_id;
    @JsonProperty("createTime")
    private String create_time;
    private String deadline;

    @Override
    public String toString() {
        return "Attendance{" +
                "attendance_id=" + attendance_id +
                ", attendance_type='" + attendance_type + '\'' +
                ", info='" + info + '\'' +
                ", attendance_time=" + attendance_time +
                ", is_end='" + is_end + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_course_id=" + fk_course_id +
                ", create_time='" + create_time + '\'' +
                ", deadline='" + deadline + '\'' +
                '}';
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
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
}
