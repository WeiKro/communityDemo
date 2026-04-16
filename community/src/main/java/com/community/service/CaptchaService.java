package com.community.service;

/**
 * 验证码服务接口
 */
public interface CaptchaService {
    
    /**
     * 生成验证码
     * @param key 验证码key（手机号或邮箱）
     * @return 验证码
     */
    String generateCaptcha(String key);
    
    /**
     * 验证验证码
     * @param key 验证码key
     * @param code 验证码
     * @return 是否正确
     */
    boolean verifyCaptcha(String key, String code);
    
    /**
     * 删除验证码
     * @param key 验证码key
     */
    void deleteCaptcha(String key);
}

