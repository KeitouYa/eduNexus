package com.gdut.education.pojo.vo;

/**
 * @Classname HomworkStuSubmitInfo
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/23 17:56
 * @Version 1.0
 */
public class HomeworkStuSubmitInfo {
    //作业信息
    private int homework_id;
    private String title;
    private String content;
    private String homework_path;
    private String homework_name;
    private String is_deleted;
    private String release_time;
    private String deadline;
    private int fk_user_id;
    private int fk_course_id;
    private String create_time;
    private int student_user_id;
    private int submit_homework_id;
    private String grade;
    private String submit_path; //可
    private String submit_name; //可
    private String note;        //可
    private String comments;
    private String submit_create_time;//提交时间
    public HomeworkStuSubmitInfo() {
    }
    @Override
    public String toString() {
        return "HomeworkStuSubmitInfo{" +
                "homework_id=" + homework_id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", homework_path='" + homework_path + '\'' +
                ", homework_name='" + homework_name + '\'' +
                ", is_deleted='" + is_deleted + '\'' +
                ", release_time='" + release_time + '\'' +
                ", deadline='" + deadline + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_course_id=" + fk_course_id +
                ", create_time='" + create_time + '\'' +
                ", student_user_id=" + student_user_id +
                ", submit_homework_id=" + submit_homework_id +
                ", grade='" + grade + '\'' +
                ", submit_path='" + submit_path + '\'' +
                ", submit_name='" + submit_name + '\'' +
                ", note='" + note + '\'' +
                ", comments='" + comments + '\'' +
                ", submit_create_time='" + submit_create_time + '\'' +
                '}';
    }
    public String getSubmit_create_time() {
        return submit_create_time;
    }
    public void setSubmit_create_time(String submit_create_time) {
        this.submit_create_time = submit_create_time;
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

    public String getIs_deleted() {
        return is_deleted;
    }

    public void setIs_deleted(String is_deleted) {
        this.is_deleted = is_deleted;
    }

    public String getRelease_time() {
        return release_time;
    }

    public void setRelease_time(String release_time) {
        this.release_time = release_time;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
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

    public int getStudent_user_id() {
        return student_user_id;
    }

    public void setStudent_user_id(int student_user_id) {
        this.student_user_id = student_user_id;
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

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
