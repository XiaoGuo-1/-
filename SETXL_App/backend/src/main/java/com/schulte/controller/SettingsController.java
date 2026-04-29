package com.schulte.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.schulte.entity.UserSetting;
import com.schulte.mapper.UserSettingMapper;
import com.schulte.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SettingsController {

    @Autowired
    private UserSettingMapper userSettingMapper;

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 400);
        result.put("message", message);
        return result;
    }

    private Long getUserId(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return JwtUtil.getUserId(token);
    }

    @GetMapping("/all")
    public Map<String, Object> getAllSettings(@RequestHeader("Authorization") String authHeader) {
        Long userId = getUserId(authHeader);
        if (userId == null) {
            return error("无效的Token");
        }

        LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSetting::getUserId, userId);
        List<UserSetting> settings = userSettingMapper.selectList(wrapper);

        Map<String, String> settingsMap = settings.stream()
                .collect(Collectors.toMap(UserSetting::getSettingKey, UserSetting::getSettingValue));
        return success("获取成功", settingsMap);
    }

    @PostMapping("/save")
    public Map<String, Object> saveSetting(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> params) {
        Long userId = getUserId(authHeader);
        if (userId == null) {
            return error("无效的Token");
        }

        String key = params.get("key");
        String value = params.get("value");
        if (key == null) {
            return error("参数不完整");
        }

        LambdaQueryWrapper<UserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserSetting::getUserId, userId).eq(UserSetting::getSettingKey, key);
        UserSetting existing = userSettingMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setSettingValue(value);
            userSettingMapper.updateById(existing);
        } else {
            UserSetting setting = new UserSetting();
            setting.setUserId(userId);
            setting.setSettingKey(key);
            setting.setSettingValue(value);
            userSettingMapper.insert(setting);
        }

        return success("保存成功", null);
    }
}
