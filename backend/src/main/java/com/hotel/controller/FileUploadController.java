package com.hotel.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.hotel.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${file.upload-dir:/app/uploads}")
    private String uploadDir;

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 校验文件类型
        String originalName = file.getOriginalFilename();
        String ext = originalName != null ? FileUtil.extName(originalName) : "";
        if (!ext.matches("(?i)(jpg|jpeg|png|gif|webp)")) {
            return Result.error("仅支持 jpg/jpeg/png/gif/webp 格式图片");
        }

        // 限制大小 5MB
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }

        // 生成唯一文件名
        String fileName = IdUtil.simpleUUID() + "." + ext;

        // 确保目录存在
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File dest = new File(dir, fileName);
        file.transferTo(dest);

        // 返回访问路径
        String url = "/uploads/" + fileName;
        return Result.success(url);
    }
}
