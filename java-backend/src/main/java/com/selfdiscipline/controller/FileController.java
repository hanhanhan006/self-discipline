package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 上传头像（需登录），返回相对 URL：/file/avatar/xxx.png
     */
    @PostMapping("/upload/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileStorageService.uploadAvatar(file);
            return Result.success("上传成功", Map.of("url", url));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 访问头像图片（免认证，供 &lt;img&gt; 标签直接加载）
     */
    @GetMapping("/avatar/{name}")
    public ResponseEntity<Resource> getAvatar(@PathVariable String name) {
        try {
            Resource resource = fileStorageService.loadAvatar(name);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileStorageService.getContentType(name)))
                    .cacheControl(org.springframework.http.CacheControl.maxAge(java.time.Duration.ofDays(7)))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
