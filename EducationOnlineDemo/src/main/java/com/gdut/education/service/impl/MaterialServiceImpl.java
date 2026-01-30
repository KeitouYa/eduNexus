package com.gdut.education.service.impl;

import com.gdut.education.mapper.MaterialMapper;
import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.vo.FileInfoInCourse;
import com.gdut.education.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Classname MaterialServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 10:11
 * @Version 1.0
 */
@Service
public class MaterialServiceImpl implements MaterialService {
    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public int addMaterialFile(Material material) {
        return materialMapper.insertSelective(material);
    }

    @Override
    public List<FileInfoInCourse> findByFk(int course_id) {
        if(course_id!=0){
            return materialMapper.selectAllFileByCourseId(course_id);
        }
        return null;
    }

    @Override
    public int deleteFile(int material_id) {
        return materialMapper.deleteById(material_id);
    }
}
