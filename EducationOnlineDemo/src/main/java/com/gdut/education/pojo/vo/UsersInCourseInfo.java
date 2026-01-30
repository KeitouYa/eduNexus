package com.gdut.education.pojo.vo;

/**
 * @Classname UsersInCourseInfo
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/19 18:13
 * @Version 1.0
 */
public class UsersInCourseInfo {
    private int user_id;
    private String user_name;
    private String phone;
    private String user_role;
    private String college;
    private String faculty;
    private String user_number;
    private String real_name;
    private String total_goal;
    private int course_id;

    @Override
    public String toString() {
        return "UsersInCourseInfo{" +
                "user_id=" + user_id +
                ", user_name='" + user_name + '\'' +
                ", phone='" + phone + '\'' +
                ", user_role='" + user_role + '\'' +
                ", college='" + college + '\'' +
                ", faculty='" + faculty + '\'' +
                ", user_number='" + user_number + '\'' +
                ", real_name='" + real_name + '\'' +
                ", total_goal='" + total_goal + '\'' +
                ", course_id=" + course_id +
                '}';
    }

    public int getCourse_id() {
        return course_id;
    }

    public void setCourse_id(int course_id) {
        this.course_id = course_id;
    }

    public UsersInCourseInfo() {
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUser_role() {
        return user_role;
    }

    public void setUser_role(String user_role) {
        this.user_role = user_role;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public String getUser_number() {
        return user_number;
    }

    public void setUser_number(String user_number) {
        this.user_number = user_number;
    }

    public String getReal_name() {
        return real_name;
    }

    public void setReal_name(String real_name) {
        this.real_name = real_name;
    }

    public String getTotal_goal() {
        return total_goal;
    }

    public void setTotal_goal(String total_goal) {
        this.total_goal = total_goal;
    }

}
