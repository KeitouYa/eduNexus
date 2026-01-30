package com.gdut.education.service;

import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.vo.FileInfoInCourse;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname MaterialService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 10:11
 * @Version 1.0
 */
public interface MaterialService {
    int addMaterialFile(Material material);
    List<FileInfoInCourse> findByFk(int course_id);
    int deleteFile(int material_id);
}
