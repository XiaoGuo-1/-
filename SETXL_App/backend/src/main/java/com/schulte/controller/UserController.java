package com.schulte.controller;

import com.schulte.entity.AccountBinding;
import com.schulte.entity.User;
import com.schulte.service.UserService;
import com.schulte.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    private Map<String, Object> success(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", message);
        return result;
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = success(message);
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 400);
        result.put("message", message);
        return result;
    }

    @PostMapping("/sendCode")
    public Map<String, Object> sendCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        if (phone == null || phone.length() != 11) {
            return error("手机号格式不正确");
        }
        userService.sendCode(phone);
        return success("验证码已发送");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        if (phone == null || phone.length() != 11) {
            return error("手机号格式不正确");
        }
        if (code == null) {
            return error("验证码不能为空");
        }
        try {
            Map<String, Object> result = userService.login(phone, code);
            return success("登录成功", result);
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        String nickname = params.get("nickname");
        String platform = params.get("platform");

        if (phone == null || phone.length() != 11) {
            return error("手机号格式不正确");
        }
        if (password == null || password.length() < 6) {
            return error("密码长度至少6位");
        }
        try {
            Map<String, Object> result = userService.register(phone, password, nickname, platform);
            return success("注册成功", result);
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/platformLogin")
    public Map<String, Object> platformLogin(@RequestBody Map<String, String> params) {
        String platform = params.get("platform");
        String openId = params.get("openId");
        String nickname = params.get("nickname");
        String avatar = params.get("avatar");

        if (platform == null || openId == null) {
            return error("参数不完整");
        }
        try {
            Map<String, Object> result = userService.loginWithPlatform(platform, openId, nickname, avatar);
            return success("登录成功", result);
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/rememberMe")
    public Map<String, Object> setRememberMe(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        Integer rememberMe = params.get("rememberMe") != null ? (Integer) params.get("rememberMe") : 0;
        userService.updateRememberMe(userId, rememberMe);
        return success("设置成功");
    }

    @GetMapping("/info")
    public Map<String, Object> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        User user = userService.getByUserId(userId);
        if (user == null) {
            return error("用户不存在");
        }
        user.setPhone(null);
        user.setPassword(null);
        return success("获取成功", user);
    }

    @PostMapping("/bind")
    public Map<String, Object> bindAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> params) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        String platform = params.get("platform");
        String platformAccount = params.get("platformAccount");
        String platformNickname = params.get("platformNickname");
        if (platform == null || platformAccount == null) {
            return error("参数不完整");
        }
        try {
            Map<String, Object> result = userService.bindAccount(userId, platform, platformAccount, platformNickname);
            if ((boolean) result.get("success")) {
                return success((String) result.get("message"));
            } else {
                return error((String) result.get("message"));
            }
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/unbind")
    public Map<String, Object> unbindAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, Object> params) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        Long bindingId = params.get("bindingId") != null ? Long.valueOf(params.get("bindingId").toString()) : null;
        if (bindingId == null) {
            return error("参数不完整");
        }
        try {
            Map<String, Object> result = userService.unbindAccount(userId, bindingId);
            if ((boolean) result.get("success")) {
                return success((String) result.get("message"));
            } else {
                return error((String) result.get("message"));
            }
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/bindings")
    public Map<String, Object> getBindings(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        List<AccountBinding> bindings = userService.getBindings(userId);
        return success("获取成功", bindings);
    }
}
