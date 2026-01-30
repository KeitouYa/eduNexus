package com.gdut.education.pojo.vo;

/**
 * @Classname UserSubmitHomeworkInCourseInfo
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 15:38
 * @Version 1.0
 */
public class UserSubmitHomeworkInCourseInfo {
    private String user_name;
    private String user_number;
    private int submit_homework_id;
    private double grade;
    private String submit_path;
    private String submit_name;
    private String homework_status;
    private String note;
    private String comments;
    private int fk_user_id;
    private int fk_homework_id;
    private String create_time;
    private String update_time;

    public UserSubmitHomeworkInCourseInfo() {
    }

    @Override
    public String toString() {
        return "UserSubmitHomeworkInCourseInfo{" +
                "user_name='" + user_name + '\'' +
                ", user_number='" + user_number + '\'' +
                ", submit_homework_id=" + submit_homework_id +
                ", grade=" + grade +
                ", submit_path='" + submit_path + '\'' +
                ", submit_name='" + submit_name + '\'' +
                ", homework_status='" + homework_status + '\'' +
                ", note='" + note + '\'' +
                ", comments='" + comments + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_homework_id=" + fk_homework_id +
                ", create_time='" + create_time + '\'' +
                ", update_time='" + update_time + '\'' +
                '}';
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getUser_number() {
        return user_number;
    }

    public void setUser_number(String user_number) {
        this.user_number = user_number;
    }

    public int getSubmit_homework_id() {
        return submit_homework_id;
    }

    public void setSubmit_homework_id(int submit_homework_id) {
        this.submit_homework_id = submit_homework_id;
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(double grade) {
        this.grade = grade;
    }

    public String getSubmit_path() {
        return submit_path;
    }

    public void setSubmit_path(String submit_path) {
        this.submit_path = submit_path;
    }

    public String getSubmit_name() {
        return submit_name;
    }

    public void setSubmit_name(String submit_name) {
        this.submit_name = submit_name;
    }

    public String getHomework_status() {
        return homework_status;
    }

    public void setHomework_status(String homework_status) {
        this.homework_status = homework_status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public int getFk_user_id() {
        return fk_user_id;
    }

    public void setFk_user_id(int fk_user_id) {
        this.fk_user_id = fk_user_id;
    }

    public int getFk_homework_id() {
        return fk_homework_id;
    }

    public void setFk_homework_id(int fk_homework_id) {
        this.fk_homework_id = fk_homework_id;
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
}
