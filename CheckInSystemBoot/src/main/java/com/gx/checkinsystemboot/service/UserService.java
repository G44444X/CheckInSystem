package com.gx.checkinsystemboot.service;

import com.gx.checkinsystemboot.entity.User;

public interface UserService {
    User getByOpenid(String openid);
    User createUser(String openid);
    User createUser(String openid, String nickname, String avatar);
    void updateUserInfo(Long userId, String nickname, String avatar);

    // 核心方法：有则更新，无则创建
    default User getOrCreateUser(String openid, String nickname, String avatar) {
        User user = getByOpenid(openid);
        if (user == null) {
            return createUser(openid, nickname, avatar);
        } else {
            updateUserInfo(user.getId(), nickname, avatar);
            return user;
        }
    }
}