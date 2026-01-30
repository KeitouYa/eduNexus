package com.gdut.education.service;

import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;

import java.util.List;

/**
 * @Classname UserService
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:33
 * @Version 1.0
 */
public interface UserService {

    /**
     * 查询所有
     * @return
     */
    List<User> findAll();

    /**
     *
     * @param user
     * @return
     */
    int insertSelective(User user);

    /**
     * 登录功能
     * @param user_name
     * @param user_password
     * @param access
     * @return
     */
    User userLogin(String user_name,String user_password, String access);

    int userRegister(User user);

    int updateUser(User user);
    int updatePassword(User user);

    User findUserById(int user_id);

    Result deleteUserById(int user_id);

    Result<List<User>> searchUserByStr(String str);

}
