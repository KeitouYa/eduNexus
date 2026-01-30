package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname SubmitHomework
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:20
 * @Version 1.0
 */
public class SubmitHomework {
    @JsonProperty("id")
    private int submit_homework_id;
    private String grade;
    @JsonProperty("path")
    private String submit_path;
    @JsonProperty("name")
    private String submit_name;
    @JsonProperty("status")
    private String homework_status; //是否已经批阅
    private String note;
    private String comments;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("homeworkId")
    private int fk_homework_id;

    @Override
    public String toString() {
        return "SubmitHomework{" +
                "submit_homework_id=" + submit_homework_id +
                ", grade=" + grade +
                ", submit_path='" + submit_path + '\'' +
                ", submit_name='" + submit_name + '\'' +
                ", homework_status='" + homework_status + '\'' +
                ", note='" + note + '\'' +
                ", comments='" + comments + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_homework_id=" + fk_homework_id +
                '}';
    }

    public String getGrade() {
        return grade;
    }

    public int getSubmit_homework_id() {
        return submit_homework_id;
    }

    public void setSubmit_homework_id(int submit_homework_id) {
        this.submit_homework_id = submit_homework_id;
    }

    public void setGrade(String grade) {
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


}
