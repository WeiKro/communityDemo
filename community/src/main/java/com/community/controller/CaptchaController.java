package com.community.controller;

import com.community.common.Result;
import com.community.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 验证码控制器
 */
@Slf4j
@RestController
@RequestMapping("/captcha")
@CrossOrigin
public class CaptchaController {
    
    private final CaptchaService captchaService;
    
    public CaptchaController(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }
    
    /**
     * 获取图形验证码
     */
    @GetMapping("/get")
    public Result<String> getCaptcha(@RequestParam String key) {
        if (key == null || key.trim().isEmpty()) {
            return Result.error("key不能为空");
        }
        
        try {
            String captchaImage = captchaService.generateCaptcha(key);
            return Result.success("验证码生成成功", captchaImage);
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            return Result.error("生成验证码失败");
        }
    }
}

