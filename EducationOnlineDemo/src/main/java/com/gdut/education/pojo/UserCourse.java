package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
/**
 * @Classname UserCourse
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 9:54
 * @Version 1.0
 */
public class UserCourse {
    @JsonProperty("id")
    private int user_course_id;
    @JsonProperty("totalGrade")
    private BigDecimal total_grade;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("courseId")
    private int fk_course_id;

    @Override
    public String toString() {
        return "UserCourse{" +
                "user_course_id=" + user_course_id +
                ", total_grade=" + total_grade +
                ", fk_user_id=" + fk_user_id +
                ", fk_course_id=" + fk_course_id +
                '}';
    }

    public int getUser_course_id() {
        return user_course_id;
    }

    public void setUser_course_id(int user_course_id) {
        this.user_course_id = user_course_id;
    }

    public BigDecimal getTotal_grade() {
        return total_grade;
    }

    public void setTotal_grade(BigDecimal total_grade) {
        this.total_grade = total_grade;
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
