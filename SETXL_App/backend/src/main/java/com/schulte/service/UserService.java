package com.schulte.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schulte.entity.User;
import com.schulte.entity.AccountBinding;
import com.schulte.mapper.UserMapper;
import com.schulte.mapper.AccountBindingMapper;
import com.schulte.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private AccountBindingMapper accountBindingMapper;

    public String sendCode(String phone) {
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        System.out.println("验证码: [" + code + "] (手机号: " + phone + ")");
        return code;
    }

    public Map<String, Object> login(String phone, String code) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = this.getOne(wrapper);

        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(phone.length() - 4));
            user.setPlatform("web");
            this.save(user);
        }

        String token = JwtUtil.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", token);
        return result;
    }

    public Map<String, Object> register(String phone, String password, String nickname, String platform) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        if (this.getOne(wrapper) != null) {
            throw new RuntimeException("该手机号已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(password);
        user.setNickname(nickname != null ? nickname : "用户" + phone.substring(phone.length() - 4));
        user.setPlatform(platform != null ? platform : "web");
        this.save(user);

        String token = JwtUtil.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", token);
        return result;
    }

    public User getByUserId(Long userId) {
        return this.getById(userId);
    }

    public void updateRememberMe(Long userId, Integer rememberMe) {
        User user = this.getById(userId);
        if (user != null) {
            user.setRememberMe(rememberMe);
            this.updateById(user);
        }
    }

    public Map<String, Object> bindAccount(Long userId, String platform, String platformAccount, String platformNickname) {
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<AccountBinding> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(AccountBinding::getPlatform, platform)
                .eq(AccountBinding::getPlatformAccount, platformAccount);
        if (accountBindingMapper.selectCount(checkWrapper) > 0) {
            result.put("success", false);
            result.put("message", "该第三方账号已被其他用户绑定");
            return result;
        }

        AccountBinding binding = new AccountBinding();
        binding.setUserId(userId);
        binding.setPlatform(platform);
        binding.setPlatformAccount(platformAccount);
        binding.setPlatformNickname(platformNickname);
        accountBindingMapper.insert(binding);

        result.put("success", true);
        result.put("message", "绑定成功");
        return result;
    }

    public Map<String, Object> unbindAccount(Long userId, Long bindingId) {
        Map<String, Object> result = new HashMap<>();

        AccountBinding binding = accountBindingMapper.selectById(bindingId);
        if (binding == null || !binding.getUserId().equals(userId)) {
            result.put("success", false);
            result.put("message", "绑定记录不存在");
            return result;
        }

        LambdaQueryWrapper<AccountBinding> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(AccountBinding::getUserId, userId);
        Long count = accountBindingMapper.selectCount(countWrapper);

        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getId, userId);
        User user = this.getOne(userWrapper);
        boolean hasPhone = user != null && user.getPhone() != null && !user.getPhone().isEmpty();

        if (count <= 1 && !hasPhone) {
            result.put("success", false);
            result.put("message", "至少保留一种登录方式，无法解绑");
            return result;
        }

        accountBindingMapper.deleteById(bindingId);
        result.put("success", true);
        result.put("message", "解绑成功");
        return result;
    }

    public List<AccountBinding> getBindings(Long userId) {
        LambdaQueryWrapper<AccountBinding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountBinding::getUserId, userId);
        return accountBindingMapper.selectList(wrapper);
    }

    public Map<String, Object> loginWithPlatform(String platform, String openId, String nickname, String avatar) {
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getOpenId, openId).eq(User::getPlatform, platform);
        User user = this.getOne(userWrapper);

        if (user == null) {
            user = new User();
            user.setOpenId(openId);
            user.setPlatform(platform);
            user.setNickname(nickname);
            user.setAvatar(avatar);
            this.save(user);
        }

        String token = JwtUtil.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", token);
        return result;
    }
}
