package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname Homework
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:15
 * @Version 1.0
 */
public class Homework {
    @JsonProperty("id")
    private int homework_id;
    private String title;
    private String content;
    @JsonProperty("path")
    private String homework_path;
    @JsonProperty("name")
    private String homework_name;
    @JsonProperty("isDeleted")
    private String is_deleted;
    @JsonProperty("releaseTime")
    private String release_time;
    private String deadline;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("courseId")
    private int fk_course_id;
    @JsonProperty("createTime")
    private String create_time;

    public Homework() {
    }

    public Homework(int homework_id, String title, String content, String homework_path, String homework_name, String release_time, String deadline) {
        this.homework_id = homework_id;
        this.title = title;
        this.content = content;
        this.homework_path = homework_path;
        this.homework_name = homework_name;
        this.release_time = release_time;
        this.deadline = deadline;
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

    @Override
    public String toString() {
        return "Homework{" +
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


}
