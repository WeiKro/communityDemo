package com.community.service.impl;

import com.community.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类
 */
@Slf4j
@Service
public class CaptchaServiceImpl implements CaptchaService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int CAPTCHA_LENGTH = 4;
    private static final long EXPIRE_TIME = 5; // 5分钟过期
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    
    public CaptchaServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    @Override
    public String generateCaptcha(String key) {
        // 生成4位随机验证码（数字+字母）
        String code = generateRandomCode();
        String redisKey = CAPTCHA_PREFIX + key;
        
        // 存储到Redis，5分钟过期
        redisTemplate.opsForValue().set(redisKey, code, EXPIRE_TIME, TimeUnit.MINUTES);
        
        log.info("生成验证码成功：key={}, code={}", key, code);
        
        // 生成图片并返回base64
        return generateCaptchaImage(code);
    }
    
    /**
     * 生成随机验证码
     */
    private String generateRandomCode() {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
    
    /**
     * 生成验证码图片
     */
    private String generateCaptchaImage(String code) {
        try {
            // 创建图片
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            
            // 设置渲染提示，提高图片质量
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // 设置背景色
            g.setColor(new Color(240, 240, 240));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            
            // 绘制边框
            g.setColor(new Color(200, 200, 200));
            g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);
            
            // 添加干扰线
            Random random = new Random();
            g.setColor(new Color(180, 180, 180));
            for (int i = 0; i < 3; i++) {
                int x1 = random.nextInt(WIDTH);
                int y1 = random.nextInt(HEIGHT);
                int x2 = random.nextInt(WIDTH);
                int y2 = random.nextInt(HEIGHT);
                g.drawLine(x1, y1, x2, y2);
            }
            
            // 绘制验证码
            g.setFont(new Font("Arial", Font.BOLD, 28));
            for (int i = 0; i < code.length(); i++) {
                // 随机颜色（深色）
                g.setColor(new Color(
                    random.nextInt(100), 
                    random.nextInt(100), 
                    random.nextInt(100)
                ));
                // 计算位置
                int x = 15 + i * 28;
                int y = 30;
                g.drawString(String.valueOf(code.charAt(i)), x, y);
            }
            
            g.dispose();
            
            // 转换为base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            baos.flush();
            byte[] bytes = baos.toByteArray();
            baos.close();
            
            String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
            log.info("验证码图片生成成功，Base64长度：{}", base64Image.length());
            
            return base64Image;
            
        } catch (Exception e) {
            log.error("生成验证码图片失败", e);
            return null;
        }
    }
    
    @Override
    public boolean verifyCaptcha(String key, String code) {
        if (key == null || code == null) {
            return false;
        }
        
        String redisKey = CAPTCHA_PREFIX + key;
        Object storedCode = redisTemplate.opsForValue().get(redisKey);
        
        if (storedCode == null) {
            log.warn("验证码不存在或已过期：key={}", key);
            return false;
        }
        
        // 不区分大小写
        boolean isValid = code.equalsIgnoreCase(storedCode.toString());
        
        if (isValid) {
            // 验证成功后删除验证码
            redisTemplate.delete(redisKey);
            log.info("验证码验证成功：key={}", key);
        } else {
            log.warn("验证码错误：key={}, input={}, correct={}", key, code, storedCode);
        }
        
        return isValid;
    }
    
    @Override
    public void deleteCaptcha(String key) {
        String redisKey = CAPTCHA_PREFIX + key;
        redisTemplate.delete(redisKey);
        log.info("删除验证码：key={}", key);
    }
}

