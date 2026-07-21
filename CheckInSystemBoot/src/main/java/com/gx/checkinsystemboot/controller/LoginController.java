package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.common.Result;
import com.gx.checkinsystemboot.entity.User;
import com.gx.checkinsystemboot.mapper.UserMapper;
import com.gx.checkinsystemboot.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    private static final String APP_ID = "wxb5a18e3b76ee0aea";
    private static final String APP_SECRET = "44de70d1b7d76b1e7828c6d05b486449";

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String code = params.get("code");
        String nickname = params.get("nickname");
        String avatar = params.get("avatar");

        System.out.println("前端传过来的nickname：" + nickname);
        System.out.println("前端传过来的avatar：" + avatar);

        if (code == null || code.isEmpty()) {
            return Result.fail("code不能为空");
        }

        try {
            String url = String.format(
                    "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    APP_ID, APP_SECRET, code
            );

            String response = restTemplate.getForObject(url, String.class);
            int openidIndex = response.indexOf("\"openid\":\"") + 10;
            int openidEnd = response.indexOf("\"", openidIndex);
            String openid = response.substring(openidIndex, openidEnd);

            User existUser = userService.getByOpenid(openid);
            User user;

            if (existUser == null) {
                // 第一次登录：创建用户
                user = userService.createUser(openid, nickname, avatar);
            } else {
                // 已存在：自动更新最新的微信昵称和头像
                user = existUser;
                user.setNickname(nickname);
                user.setAvatar(avatar);
                userMapper.updateById(user);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("userInfo", user);
            return Result.success(data);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error();
        }
    }
}