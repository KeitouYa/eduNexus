package com.gdut.education.controller;

import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.vo.FileInfoInCourse;
import com.gdut.education.result.Result;
import com.gdut.education.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Classname MaterialController
 * @Description Material management controller
 * @Author 吴明慧
 * @Date 2022/10/22 20:24
 * @Version 1.0
 */
@RestController
@RequestMapping("/material")
public class MaterialController {
    @Autowired
    private MaterialService materialService;

    /**
     * Get all materials by course ID
     */
    @RequestMapping("/getMaterialsByCourseId")
    public Result<List<FileInfoInCourse>> getMaterialsByCourseId(int courseId){
        List<FileInfoInCourse> materials = materialService.findByFk(courseId);
        return new Result<>(0,"Query all materials in this course!",materials);
    }

    /**
     * Upload material
     */
    @RequestMapping("/uploadMaterial")
    public Result uploadMaterial(int courseId, int userId, String path, String name){
        Material material = new Material();
        material.setFk_course_id(courseId);
        material.setFk_user_id(userId);
        material.setMaterial_path(path);
        material.setMaterial_name(name);
        int re = materialService.addMaterialFile(material);
        if(re == 1){
            return new Result(0,"Material uploaded successfully!");
        }
        return new Result(1,"Failed to upload material!");
    }

    /**
     * Delete material
     */
    @RequestMapping("/deleteMaterial")
    public Result deleteMaterial(int materialId){
        int re = materialService.deleteFile(materialId);
        if(re == 1){
            return new Result(0,"Material deleted successfully!");
        }
        return new Result<>(1,"Failed to delete material!");
    }
}
