package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.common.Result;
import com.gx.checkinsystemboot.common.SysLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @SysLog(module = "测试模块", operation = "测试日志接口")
    @GetMapping("/test/log")
    public Result test() {
        return Result.success("日志测试成功");
    }
}