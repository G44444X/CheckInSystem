package com.gx.checkinsystemboot.entity;

import lombok.Data;

@Data
public class WeixinSessionResponse {
    // 错误码
    private Integer errcode;
    // 错误信息
    private String errmsg;
    // 用户唯一标识（小程序下唯一）
    private String openid;
    // 会话密钥，用于解密用户敏感数据（手机号、用户信息）
    private String session_key;
}