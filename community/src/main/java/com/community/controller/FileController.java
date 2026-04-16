package com.community.controller;

import com.community.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/file")
public class FileController {

    // 允许的图片格式
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    
    // 最大文件大小（5MB）
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    // 获取项目根目录
    private static final String PROJECT_PATH = System.getProperty("user.dir");
    
    // 上传路径（使用绝对路径）
    // 如果当前目录已经是 community，则不需要加 /community
    // 如果当前目录是 BSHJ，则需要加 /community
    private static final String UPLOAD_DIR = getUploadDirectory();

    /**
     * 上传图片
     * @param file 图片文件
     * @return 返回文件名
     */
    @PostMapping("/upload")
    public Result uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            // 1. 校验文件是否为空
            if (file == null || file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }

            // 2. 校验文件大小
            if (file.getSize() > MAX_FILE_SIZE) {
                return Result.error("文件大小不能超过5MB");
            }

            // 3. 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return Result.error("文件名不能为空");
            }

            // 4. 校验文件扩展名
            String extension = getFileExtension(originalFilename);
            if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
                return Result.error("只支持上传图片格式：jpg、jpeg、png、gif、webp");
            }

            // 5. 生成唯一文件名（UUID + 时间戳 + 扩展名）
            String fileName = UUID.randomUUID().toString().replace("-", "") 
                            + "_" + System.currentTimeMillis() 
                            + "." + extension;

            // 6. 确保上传目录存在
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                System.out.println("创建上传目录: " + uploadDir.getAbsolutePath() + " - " + (created ? "成功" : "失败"));
            }

            // 7. 保存文件
            File destFile = new File(UPLOAD_DIR + fileName);
            System.out.println("准备保存文件到: " + destFile.getAbsolutePath());
            file.transferTo(destFile);
            System.out.println("文件保存成功: " + fileName);

            // 8. 返回文件名（前端使用时需要拼接完整路径）
            return Result.success(fileName);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取上传目录
     */
    private static String getUploadDirectory() {
        String baseDir = PROJECT_PATH;
        
        // 检查当前目录是否包含 src/main/resources
        File testDir = new File(baseDir, "src" + File.separator + "main" + File.separator + "resources");
        if (!testDir.exists()) {
            // 如果不存在，可能是在父目录，尝试加上 community
            baseDir = baseDir + File.separator + "community";
        }
        
        String uploadPath = baseDir + File.separator + "src" + File.separator + "main" + File.separator + 
                           "resources" + File.separator + "static" + File.separator + "uploads" + 
                           File.separator + "complaints" + File.separator;
        System.out.println("上传目录路径: " + uploadPath);
        return uploadPath;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }
}

