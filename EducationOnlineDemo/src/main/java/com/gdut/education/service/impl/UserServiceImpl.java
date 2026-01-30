package com.gdut.education.service.impl;

import com.gdut.education.mapper.UserMapper;
import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;
import com.gdut.education.service.UserService;
import com.gdut.education.utils.AboutSpringUtil;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @Classname UserServiceImpl
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:41
 * @Version 1.0
 */
@Service
public class UserServiceImpl implements UserService {
    //获取mapper对象
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> findAll() {
       return userMapper.findAll();
    }

    @Override
    public int insertSelective(User user) {
        return userMapper.insertSelective(user);
    }

    /**
     * 系统登录判断
     * @param user_name
     * @param user_password
     * @param access
     * @return
     */
    @Override
    public User userLogin(String user_name, String user_password, String access) {
        //暂时先不进行密码加密
        if(AboutSpringUtil.idIsSpringEquals(access,"2")){
            //1——管理员
            System.out.println("管理员登录: " + user_name);
            String pwd = DigestUtils.md5DigestAsHex(user_password.getBytes());
            return userMapper.adminLogin(user_name,pwd);
        }else if(AboutSpringUtil.idIsSpringEquals(access,"1")){
            //2——教师
            System.out.println("教师登录: " + user_name);
            String pwd = DigestUtils.md5DigestAsHex(user_password.getBytes());
            return userMapper.teacherLogin(user_name,pwd);
        }else if(AboutSpringUtil.idIsSpringEquals(access,"0")){
            //3——学生
            System.out.println("学生登录: " + user_name);
            String pwd = DigestUtils.md5DigestAsHex(user_password.getBytes());
            return userMapper.studentLogin(user_name,pwd);
        }
        return null;
    }

    /**
     * User register
     * @param user
     * @return
     */
    @Override
    public int userRegister(User user){
        try {
            // Check if username or phone already registered
            List<User> users = userMapper.findAll();
            for(User u:users){
                if(AboutSpringUtil.idIsSpringEquals(u.getUser_name(),user.getUser_name())){
                    return 2;
                }

                if(AboutSpringUtil.idIsSpringEquals(u.getPhone(),user.getPhone())){
                    return 3;
                }
            }
            // Not registered, can add
            // Password encryption
            if(user.getUser_password() != null && !user.getUser_password().isEmpty()) {
                user.setUser_password(DigestUtils.md5DigestAsHex(user.getUser_password().getBytes()));
            }
            // Set role access
            String role = user.getUser_role();
            if(AboutSpringUtil.idIsSpringEquals("Teacher", role) || AboutSpringUtil.idIsSpringEquals("教师", role)){
                user.setAccess("1");
            }else if(AboutSpringUtil.idIsSpringEquals("Student", role) || AboutSpringUtil.idIsSpringEquals("学生", role)){
                user.setAccess("0");
            }
            int re = userMapper.insertSelective(user);
            return re;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    //更新用户信息
    public int updateUser(User user){
        //查询该用户名是否已注册
        //这里直接用查询所有来尽心，减少与数据库的链接
        List<User> users = userMapper.findAll();
        for(User u:users){
            if(user.getUser_id()!=u.getUser_id() && AboutSpringUtil.idIsSpringEquals(u.getUser_name(),user.getUser_name()) ){
                System.out.println("me："+u.getUser_id()+" meme:"+user.getUser_id());
                return 2;
            }
        }
        //选择性更新
        return userMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public int updatePassword(User user) {
        return userMapper.updatePwdById(user);
    }

    @Override
    public User findUserById(int user_id) {
        return userMapper.selectById(user_id);
    }

    /**
     * 删除用户
     * @param user_id
     * @return
     */
    @Override
    public Result deleteUserById(int user_id) {
        int re = userMapper.deleteByID(user_id);
        if(re == 1){
            return new Result(0,"用户删除成功！");
        }
        return new Result(1,"用户删除失败！");
    }

    @Override
    public Result<List<User>> searchUserByStr(String str) {
        List<User> users = userMapper.selectByStr(str);
        return new Result<>(0,"用户模糊查询",users);
    }


}
