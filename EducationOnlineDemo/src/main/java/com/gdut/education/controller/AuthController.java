package com.gdut.education.controller;

import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;
import com.gdut.education.service.UserService;
import com.gdut.education.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Login endpoint - returns access token and refresh token
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        String access = loginRequest.get("role"); // 0=student, 1=teacher, 2=admin

        if (username == null || password == null || access == null) {
            return new Result<>(1, "Username, password and role are required");
        }

        try {
            User user = userService.userLogin(username, password, access);
            if (user == null) {
                return new Result<>(1, "Invalid credentials. Please check your role, username or password.");
            }

            // Generate tokens
            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = jwtUtil.generateRefreshToken(user);

            // Build response
            Map<String, Object> data = new HashMap<>();

            // User info (without password)
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getUser_id());
            userInfo.put("username", user.getUser_name());
            userInfo.put("phone", user.getPhone());
            userInfo.put("role", Integer.parseInt(user.getAccess()));
            userInfo.put("college", user.getCollege());
            userInfo.put("faculty", user.getFaculty());
            userInfo.put("userNumber", user.getUser_number());
            userInfo.put("realName", user.getReal_name());

            data.put("user", userInfo);
            data.put("accessToken", accessToken);
            data.put("refreshToken", refreshToken);

            return new Result<>(0, "Login successful", data);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result<>(1, "Sign in failed. System is under maintenance.");
        }
    }

    /**
     * Refresh token endpoint
     */
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refresh(@RequestBody Map<String, String> refreshRequest) {
        String refreshToken = refreshRequest.get("refreshToken");

        if (refreshToken == null || refreshToken.isEmpty()) {
            return new Result<>(1, "Refresh token is required");
        }

        try {
            // Validate refresh token
            if (!jwtUtil.validateToken(refreshToken)) {
                return new Result<>(401, "Refresh token is invalid or expired");
            }

            // Get user info from token
            String userIdStr = jwtUtil.getUserIdFromToken(refreshToken);
            int userId = Integer.parseInt(userIdStr);

            // Get user from database
            User user = userService.findUserById(userId);
            if (user == null) {
                return new Result<>(1, "User not found");
            }

            // Generate new tokens
            String newAccessToken = jwtUtil.generateAccessToken(user);
            String newRefreshToken = jwtUtil.generateRefreshToken(user);

            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", newAccessToken);
            data.put("refreshToken", newRefreshToken);

            return new Result<>(0, "Token refreshed successfully", data);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result<>(1, "Token refresh failed");
        }
    }

    /**
     * Logout endpoint (optional - for token blacklist implementation)
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // For stateless JWT, logout is handled on the client side
        // This endpoint can be used for token blacklist implementation in the future
        return new Result<>(0, "Logged out successfully");
    }

    /**
     * Get current user info
     */
    @GetMapping("/me")
    public Result<Map<String, Object>> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return new Result<>(401, "Unauthorized");
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return new Result<>(401, "Token is invalid or expired");
            }

            String userIdStr = jwtUtil.getUserIdFromToken(token);
            int userId = Integer.parseInt(userIdStr);

            User user = userService.findUserById(userId);
            if (user == null) {
                return new Result<>(1, "User not found");
            }

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getUser_id());
            userInfo.put("username", user.getUser_name());
            userInfo.put("phone", user.getPhone());
            userInfo.put("role", Integer.parseInt(user.getAccess()));
            userInfo.put("college", user.getCollege());
            userInfo.put("faculty", user.getFaculty());
            userInfo.put("userNumber", user.getUser_number());
            userInfo.put("realName", user.getReal_name());

            return new Result<>(0, "User info retrieved successfully", userInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result<>(1, "Failed to retrieve user info");
        }
    }
}
