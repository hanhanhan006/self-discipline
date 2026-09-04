package com.selfdiscipline.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务：MinIO 优先，本地磁盘降级
 */
public interface FileStorageService {

    String AVATAR_URL_PREFIX = "/file/avatar/";

    /**
     * 上传头像，返回可直接访问的相对 URL（/file/avatar/xxx.png）
     * MinIO 不可用时自动降级为本地磁盘存储
     */
    String uploadAvatar(MultipartFile file);

    /**
     * 按文件名读取头像：先查本地降级目录，再查 MinIO
     *
     * @throws RuntimeException 文件不存在时抛出
     */
    Resource loadAvatar(String name);

    /**
     * 根据文件扩展名推断 Content-Type
     */
    String getContentType(String name);
}
