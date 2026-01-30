package com.gdut.education.pojo.vo;

/**
 * @Classname FileInfoInCourse
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/23 16:01
 * @Version 1.0
 */
public class FileInfoInCourse {
    private int material_id;
    private String material_name;
    private String material_path;
    private String material_description;
    private int fk_user_id;
    private int fk_course_id;
    private String user_name;
    private String phone;

    @Override
    public String toString() {
        return "FileInfoInCourse{" +
                "material_id=" + material_id +
                ", material_name='" + material_name + '\'' +
                ", material_path='" + material_path + '\'' +
                ", material_description='" + material_description + '\'' +
                ", fk_user_id=" + fk_user_id +
                ", fk_course_id=" + fk_course_id +
                ", user_name='" + user_name + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public FileInfoInCourse() {
    }



    public int getMaterial_id() {
        return material_id;
    }

    public void setMaterial_id(int material_id) {
        this.material_id = material_id;
    }

    public String getMaterial_name() {
        return material_name;
    }

    public void setMaterial_name(String material_name) {
        this.material_name = material_name;
    }

    public String getMaterial_path() {
        return material_path;
    }

    public void setMaterial_path(String material_path) {
        this.material_path = material_path;
    }

    public String getMaterial_description() {
        return material_description;
    }

    public void setMaterial_description(String material_description) {
        this.material_description = material_description;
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

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }


}
