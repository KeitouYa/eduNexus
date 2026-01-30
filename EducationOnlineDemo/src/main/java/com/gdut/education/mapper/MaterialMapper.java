package com.gdut.education.mapper;

import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.vo.FileInfoInCourse;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname MaterialMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/22 19:44
 * @Version 1.0
 */
@Mapper
public interface MaterialMapper {
    //选择性插入
    int insertSelective(Material material);

    List<Material> selectAllByFk(int course_id);

    List<FileInfoInCourse> selectAllFileByCourseId(int course_id);
    int deleteById (int material_id);
}
