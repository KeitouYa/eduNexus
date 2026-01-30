package com.gdut.education.pojo.vo;

/**
 * @Classname SunmitHomeworkSituationAll
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/24 22:51
 * @Version 1.0
 */
public class SubmitHomeworkSituationAll {
    private int homework_id;
    private String title;
    private String content;
    private String homework_path;
    private String homework_name;
    private String deadline;
    private int submit_homework_id;
    private String grade;
    private String comments;
    private String submit_path;
    private String submit_name;
    private String note;

    public SubmitHomeworkSituationAll() {
    }

    @Override
    public String toString() {
        return "SubmitHomeworkSituationAll{" +
                "homework_id=" + homework_id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", homework_path='" + homework_path + '\'' +
                ", homework_name='" + homework_name + '\'' +
                ", deadline='" + deadline + '\'' +
                ", submit_homework_id=" + submit_homework_id +
                ", grade='" + grade + '\'' +
                ", comments='" + comments + '\'' +
                ", submit_path='" + submit_path + '\'' +
                ", submit_name='" + submit_name + '\'' +
                ", note='" + note + '\'' +
                '}';
    }

    public int getHomework_id() {
        return homework_id;
    }

    public void setHomework_id(int homework_id) {
        this.homework_id = homework_id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getHomework_path() {
        return homework_path;
    }

    public void setHomework_path(String homework_path) {
        this.homework_path = homework_path;
    }

    public String getHomework_name() {
        return homework_name;
    }

    public void setHomework_name(String homework_name) {
        this.homework_name = homework_name;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public int getSubmit_homework_id() {
        return submit_homework_id;
    }

    public void setSubmit_homework_id(int submit_homework_id) {
        this.submit_homework_id = submit_homework_id;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
