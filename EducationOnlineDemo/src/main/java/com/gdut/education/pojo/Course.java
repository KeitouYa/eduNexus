package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname Course
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 9:48
 * @Version 1.0
 */
public class Course {
    @JsonProperty("id")
    private int course_id;
    @JsonProperty("name")
    private String course_name;
    @JsonProperty("code")
    private String course_code; //加课码
    private String introduce;
    private String semester;
    private String term;
    @JsonProperty("userId")
    private int fk_user_id;

    public Course(){

    }

    //构造器
    public Course(String course_name, String introduce, String semester, String term, int fk_user_id){
        this.course_name = course_name;
        this.introduce = introduce;
        this.semester = semester;
        this.term = term;
        this.fk_user_id= fk_user_id;

    }

    public Course(String course_name, String course_code, String introduce, String semester, String term) {
        this.course_name = course_name;
        this.course_code = course_code;
        this.introduce = introduce;
        this.semester = semester;
        this.term = term;
    }


    @Override
    public String toString() {
        return "Course{" +
                "course_id=" + course_id +
                ", course_name='" + course_name + '\'' +
                ", course_code='" + course_code + '\'' +
                ", introduce='" + introduce + '\'' +
                ", semester='" + semester + '\'' +
                ", term='" + term + '\'' +
                ", fk_user_id=" + fk_user_id +
                '}';
    }

    public int getCourse_id() {
        return course_id;
    }

    public void setCourse_id(int course_id) {
        this.course_id = course_id;
    }

    public String getCourse_name() {
        return course_name;
    }

    public void setCourse_name(String course_name) {
        this.course_name = course_name;
    }

    public String getCourse_code() {
        return course_code;
    }

    public void setCourse_code(String course_code) {
        this.course_code = course_code;
    }

    public String getIntroduce() {
        return introduce;
    }

    public void setIntroduce(String introduce) {
        this.introduce = introduce;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public int getFk_user_id() {
        return fk_user_id;
    }

    public void setFk_user_id(int fk_user_id) {
        this.fk_user_id = fk_user_id;
    }
}
