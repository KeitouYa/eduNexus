package com.gdut.education.controller_test;

import com.gdut.education.mapper.UserMapper;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Classname OnlyTest
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/14 21:12
 * @Version 1.0
 */
@RestController
@RequestMapping("/test")
public class OnlyTest {
    //获取mapper对象
    @Autowired
    private UserMapper userMapper;

    @RequestMapping("/testLogin")
    public void testLogin(String user_name, String user_password){
        System.out.println(userMapper.adminLogin(user_name,user_password));
    }


    @RequestMapping("/test1")
    public void test(){
        System.out.println("测试");
    }

}
