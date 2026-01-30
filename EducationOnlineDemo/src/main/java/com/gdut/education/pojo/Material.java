package com.gdut.education.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @Classname Material
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 10:05
 * @Version 1.0
 */
public class Material {
    @JsonProperty("id")
    private int material_id;
    @JsonProperty("name")
    private String material_name;
    @JsonProperty("path")
    private String material_path;
    @JsonProperty("description")
    private String material_description;
    @JsonProperty("downloadNumber")
    private int download_number;
    @JsonProperty("userId")
    private int fk_user_id;
    @JsonProperty("courseId")
    private int fk_course_id;

    @Override
    public String toString() {
        return "Material{" +
                "material_id=" + material_id +
                ", material_name='" + material_name + '\'' +
                ", material_path='" + material_path + '\'' +
                ", material_description='" + material_description + '\'' +
                ", download_number=" + download_number +
                ", fk_user_id=" + fk_user_id +
                ", fk_course_id=" + fk_course_id +
                '}';
    }

    public Material() {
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

    public int getDownload_number() {
        return download_number;
    }

    public void setDownload_number(int download_number) {
        this.download_number = download_number;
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
