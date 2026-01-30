package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname User
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:20
 * @Version 1.0
 */
public class User {
    @JsonProperty("id")
    private int user_id;
    @JsonProperty("username")
    private String user_name;
    @JsonIgnore
    private String user_password;
    private String phone;
    @JsonProperty("role")
    private String user_role;
    private String access;
    private String college;
    private String faculty;
    @JsonProperty("userNumber")
    private String user_number;
    @JsonProperty("realName")
    private String real_name;

    public User(){

    }

    //注册用的
    public User(String user_name, String user_password, String phone, String user_role, String college){
        this.user_name = user_name;
        this.user_password = user_password;
        this.phone = phone;
        this.user_role = user_role;
        this.college = college;
    }

    public User(String user_name, String user_password, String phone, String user_role, String college, String faculty) {
        this.user_name = user_name;
        this.user_password = user_password;
        this.phone = phone;
        this.user_role = user_role;
        this.college = college;
        this.faculty = faculty;
    }

    public User(String user_name, String user_password, String phone, String user_role, String college, String faculty, String user_number, String real_name){
        this.user_name = user_name;
        this.user_password = user_password;
        this.phone = phone;
        this.user_role = user_role;
        this.college = college;
        this.faculty = faculty;
        this.user_number = user_number;
        this.real_name = real_name;
    }

    public String getReal_name() {
        return real_name;
    }

    public void setReal_name(String real_name) {
        this.real_name = real_name;
    }

    @Override
    public String toString() {
        return "User{" +
                "user_id=" + user_id +
                ", user_name='" + user_name + '\'' +
                ", user_password='" + user_password + '\'' +
                ", phone='" + phone + '\'' +
                ", user_role='" + user_role + '\'' +
                ", access='" + access + '\'' +
                ", college='" + college + '\'' +
                ", faculty='" + faculty + '\'' +
                ", user_number='" + user_number + '\'' +
                ", real_name='" + real_name + '\'' +
                '}';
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

    public String getUser_password() {
        return user_password;
    }

    public void setUser_password(String user_password) {
        this.user_password = user_password;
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

    public String getAccess() {
        return access;
    }

    public void setAccess(String access) {
        this.access = access;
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
}
