package com.gdut.education.mapper;

import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.vo.UserSubmitHomeworkInCourseInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname SubmitHomeworkMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:33
 * @Version 1.0
 */
@Mapper
public interface SubmitHomeworkMapper {
    List<UserSubmitHomeworkInCourseInfo> selectByHomeworkId(int homework_id);

    /**
     * Store teacher grading info
     */
    int updateSelective(SubmitHomework submitHomework);

    int insertSubmitHomework(SubmitHomework submitHomework);

    // Get submission by homework ID and user ID
    SubmitHomework selectByHomeworkIdAndUserId(int homework_id, int user_id);

}
