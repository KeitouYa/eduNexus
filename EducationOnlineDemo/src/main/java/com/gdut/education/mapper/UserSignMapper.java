package com.gdut.education.mapper;

import com.gdut.education.pojo.UserSign;
import com.gdut.education.pojo.vo.UserSignInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Classname UsersignMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/28 10:34
 * @Version 1.0
 */
@Mapper
public interface UserSignMapper {
    List<UserSign> selectUserSignNumByAttendanceId(int attendance_id);
    List<UserSignInfo> selectByFkAttendanceID(int attendance);

    int updateSelective(UserSign userSign);
    // Selective insert
    int insertSelective(UserSign userSign);

    // Check if user has signed for attendance
    UserSign selectByUserIdAndAttendanceId(int user_id, int attendance_id);
}
