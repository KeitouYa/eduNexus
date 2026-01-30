package com.gdut.education.pojo.vo;

/**
 * @Classname CourseAttendanceSituationStatistic
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/24 17:32
 * @Version 1.0
 */

/**
 * 数据可视化数据准备
 */
public class CourseAttendanceSituationStatistic {
    private int course_id;
    private int teacher_id;
    private int student_num;
    private int attendance_id;
    private String create_time;
    private String  sign_result;
    private int student_sign_num;
    private int user_sign_id;
    private double rate;

    public CourseAttendanceSituationStatistic() {
    }

    @Override
    public String toString() {
        return "CourseAttendanceSituationStatistic{" +
                "course_id=" + course_id +
                ", teacher_id=" + teacher_id +
                ", student_num=" + student_num +
                ", attendance_id=" + attendance_id +
                ", create_time='" + create_time + '\'' +
                ", sign_result='" + sign_result + '\'' +
                ", student_sign_num=" + student_sign_num +
                ", user_sign_id=" + user_sign_id +
                ", rate=" + rate +
                '}';
    }

    public int getCourse_id() {
        return course_id;
    }

    public void setCourse_id(int course_id) {
        this.course_id = course_id;
    }

    public int getTeacher_id() {
        return teacher_id;
    }

    public void setTeacher_id(int teacher_id) {
        this.teacher_id = teacher_id;
    }

    public int getStudent_num() {
        return student_num;
    }

    public void setStudent_num(int student_num) {
        this.student_num = student_num;
    }

    public int getAttendance_id() {
        return attendance_id;
    }

    public void setAttendance_id(int attendance_id) {
        this.attendance_id = attendance_id;
    }

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
    }

    public String getSign_result() {
        return sign_result;
    }

    public void setSign_result(String sign_result) {
        this.sign_result = sign_result;
    }

    public int getStudent_sign_num() {
        return student_sign_num;
    }

    public void setStudent_sign_num(int student_sign_num) {
        this.student_sign_num = student_sign_num;
    }

    public int getUser_sign_id() {
        return user_sign_id;
    }

    public void setUser_sign_id(int user_sign_id) {
        this.user_sign_id = user_sign_id;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }
}
