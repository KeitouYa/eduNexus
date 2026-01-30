package com.gdut.education.pojo.vo;

/**
 * @Classname UserSignInfo
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/22 11:19
 * @Version 1.0
 */
public class UserSignInfo {
    private int user_sign_id;
    private String user_name;
    private String user_number;
    private String update_time;
    private String sign_result;

    @Override
    public String toString() {
        return "UserSignInfo{" +
                "user_sign_id=" + user_sign_id +
                ", user_name='" + user_name + '\'' +
                ", user_number='" + user_number + '\'' +
                ", update_time='" + update_time + '\'' +
                ", sign_result='" + sign_result + '\'' +
                '}';
    }

    public UserSignInfo() {
    }

    public int getUser_sign_id() {
        return user_sign_id;
    }

    public void setUser_sign_id(int user_sign_id) {
        this.user_sign_id = user_sign_id;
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

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    public String getSign_result() {
        return sign_result;
    }

    public void setSign_result(String sign_result) {
        this.sign_result = sign_result;
    }
}
