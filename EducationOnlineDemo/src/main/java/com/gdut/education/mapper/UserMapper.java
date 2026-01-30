package com.gdut.education.mapper;

import com.gdut.education.pojo.User;
import org.apache.ibatis.annotations.Mapper;

import java.lang.ref.SoftReference;
import java.util.List;

/**
 * @Classname UserMapper
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:42
 * @Version 1.0
 */
@Mapper
public interface UserMapper {
    //--------查询------------
    /**
     * 查询所有
     * @return
     */
    List<User> findAll();

    /**
     * 根据id查询
     * @param user_id
     * @return
     */
    User selectById(int user_id);

    /***
     * 根据用户名查询 user_name
     * @param user_name
     * @return
     */
    User selectByUserName(String user_name);

    /**
     * 模糊查询
     * @param str
     * @return
     */
    List<User> selectByStr(String str);


    /**
     * 登录——视图查询
     */
    /**
     * 1——查询是否在管理员表中
     * @param user_name 管理员名
     * @param user_password 密码
     * @return
     */
    User adminLogin(String user_name,String user_password);

    /**
     * 2——查询是否在教师表中
     * @param user_name
     * @param user_password
     * @return
     */
    User teacherLogin(String user_name,String user_password);

    /**
     * 3——查询是否在学生表中
     * @param user_name
     * @param user_password
     * @return
     */
    User studentLogin(String user_name,String user_password);




    //-------插入(增)------------

    /**
     * 选择性插入，如果有外键，必须提前设置外键的值，否则会报错 - 不过这个用户表是没有外键的
     * @param user
     * @return
     */
    int insertSelective(User user);


    //-------修改----------------

    /**
     * 根据ID，选择性更新，只更新部分信息，其余信息不做改动
     * @param user
     * @return
     */
    int updateByPrimaryKeySelective(User user);

    int updatePwdById(User user);

//    int updateByUserNameSelective(User user);

    //-------删除----------------

    /**
     * 根据id删除用户
     * @param user_id
     * @return
     */
    int deleteByID(int user_id);

    /**
     * 根据用户名删除用户
     * @param user_name
     * @return
     */
    int deleteByName(String user_name);

}
