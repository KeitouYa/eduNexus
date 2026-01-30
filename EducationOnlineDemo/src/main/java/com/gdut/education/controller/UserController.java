package com.gdut.education.controller;

import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;
import com.gdut.education.result.ResultOnlyData;
import com.gdut.education.service.UserService;
import com.gdut.education.utils.AboutSpringUtil;
import com.gdut.education.utils.GetRandomNum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.print.attribute.ResolutionSyntax;
import java.util.List;

/**
 * @Classname UserController
 * @Description User management controller
 * @Author 吴明慧
 * @Date 2022/9/25 11:47
 * @Version 1.0
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    // Verification code
    private String msg = "";

    /**
     * Get all users
     */
    @RequestMapping("/getAllUsers")
    public Result<List<User>> getAllUsers(){
        List<User> users = userService.findAll();
        return new Result<>(0,"Query all users",users,(long)users.size());
    }

    /**
     * Get user info by ID
     */
    @RequestMapping("/getUserInfo")
    public Result<User> getUserInfo(int userId){
        User user = userService.findUserById(userId);
        if(user != null){
            return new Result<>(0,"Query user info successful",user);
        }
        return new Result<>(1,"User not found");
    }

    /**
     * Delete user by ID
     */
    @RequestMapping("/deleteUser")
    public Result deleteUser(int userId){
        return userService.deleteUserById(userId);
    }

    /**
     * Add user
     */
    @RequestMapping("/addUser")
    public Result addUser(String username, String password, String phone, String role){
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        User user = new User(username,password,phone,role,null,null);

        if(AboutSpringUtil.idIsSpringEquals("Teacher",role) || AboutSpringUtil.idIsSpringEquals("教师",role)){
            user.setAccess("1");
        }else if(AboutSpringUtil.idIsSpringEquals("Student",role) || AboutSpringUtil.idIsSpringEquals("学生",role)){
            user.setAccess("0");
        }
        if(userService.insertSelective(user) == 1){
            return new Result(0,"User added successfully");
        }
        return new Result(1,"Failed to add user!");
    }

    /**
     * Admin add user
     */
    @RequestMapping("/adminAddUser")
    public Result adminAddUser(String username, String password, String phone, String role, String college, String userNumber, String faculty, String realName){
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        User user = new User(username,password,phone,role,college,faculty,userNumber,realName);
        if(AboutSpringUtil.idIsSpringEquals("Teacher",role) || AboutSpringUtil.idIsSpringEquals("教师",role)){
            user.setAccess("1");
        }else if(AboutSpringUtil.idIsSpringEquals("Student",role) || AboutSpringUtil.idIsSpringEquals("学生",role)){
            user.setAccess("0");
        } else if(AboutSpringUtil.idIsSpringEquals("Admin",role) || AboutSpringUtil.idIsSpringEquals("管理员",role)){
            user.setAccess("2");
        }
        if(userService.insertSelective(user) == 1){
            return new Result(0,"User added successfully");
        }
        return new Result(1,"Failed to add user!");
    }

    /**
     * User login
     * @param username
     * @param password
     * @param access
     * @return
     */
    @RequestMapping("/login")
    public Result<User> login(String username, String password, String access){
        try {
            User user = userService.userLogin(username,password,access);
            if(user == null){
                return new Result(1, "Login failed, please check your role, username or password!");
            }else{
                return new Result<>(0,"Login successful!",user);
            }
        }catch (Exception e) {
            e.printStackTrace();
            return new Result(1, "Login failed, system is under maintenance!");
        }
    }

    /**
     * Update user info
     */
    @RequestMapping("/updateUserInfo")
    public Result updateUserInfo(int userId, String username, String college, String faculty, String userNumber, String realName){
        User user = new User();
        user.setUser_id(userId);
        user.setUser_name(username);
        user.setCollege(college);
        user.setFaculty(faculty);
        user.setUser_number(userNumber);
        user.setReal_name(realName);
        int re = userService.updateUser(user);
        if(re == 1){
            // Update successful, return updated user info
            User user2 = userService.findUserById(userId);
            if(user != null){
                return new Result<>(0,"Update successful!",user2);
            }
            return new Result<>(1,"Failed to return user info");
        }else if(re == 2){
            return new Result(1,"Username already registered!");
        }
        return new Result(1,"Operation failed, please try again!");
    }

    /**
     * User register
     * @param username
     * @param password
     * @param phone
     * @param role
     * @param college
     * @return
     */
    @RequestMapping("/register")
    public Result register(String username, String password, String phone, String role, String college){
        User user = new User(username,password,phone,role,college);
        int re = userService.userRegister(user);
        if(re == 1){
            return new Result<>(0,"Registration successful!");
        }else if(re ==2 ){
            return new Result(1,"Username already registered, please try another!");
        }else if(re ==3 ){
            return new Result(1,"Phone number already registered, please try another!");
        }else {
            return new Result<>(1,"Registration failed, please try again!");
        }
    }

    /**
     * Send verification code to phone (simulated)
     */
    @RequestMapping("/sendMessageToPhone")
    public Result<User> sendMessageToPhone(String username,String phone){
        // Check if username and phone match
        List<User> users = userService.findAll();
        int flag =0 ;
        for (User u:users) {
            if(AboutSpringUtil.idIsSpringEquals(u.getUser_name(),username) && AboutSpringUtil.idIsSpringEquals(u.getPhone(),phone)){
                // Set random verification code
                msg = GetRandomNum.getRandom();
                flag = 1;
                return new Result(0,msg,u);
            }
        }
        if(flag == 0){
            return new Result(1,"Username or phone not found, please try again!");
        }
        return new Result(1,"Failed to send, please try again!");
    }

    /**
     * Update password
     */
    @RequestMapping("/updatePassword")
    public Result updatePassword(int userId, String password){
        if(userId ==0){
            return new Result(1,"Failed to update password");
        }
        User user = new User();
        user.setUser_id(userId);
        String p = DigestUtils.md5DigestAsHex(password.getBytes());
        user.setUser_password(p);
        int re = userService.updatePassword(user);
        if(re==1){
            return new Result(0,"Password updated successfully!");
        }
        return new Result(1,"Failed to update password");
    }

    /**
     * Verify verification code
     */
    @RequestMapping("/verifyCode")
    public Result verifyCode(String code) {
        if (AboutSpringUtil.idIsSpringEquals(msg, code)) {
            return new Result(0, "Verification successful!");
        }
        return new Result(1, "Invalid verification code, please try again!");
    }

    /**
     * Search users by keyword
     */
    @RequestMapping("/searchUsers")
    public Result<List<User>> searchUsers(String str){
        return userService.searchUserByStr(str);
    }
}
