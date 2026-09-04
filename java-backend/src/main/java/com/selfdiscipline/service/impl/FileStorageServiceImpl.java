package com.selfdiscipline.service.impl;

import com.selfdiscipline.service.FileStorageService;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetObjectResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageServiceImpl.class);

    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024; // 2MB

    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "webp"));

    /** 文件名仅允许 UUID 风格字符，防止路径穿越 */
    private static final Pattern SAFE_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-]+\\.[a-zA-Z0-9]+$");

    private static final String AVATAR_DIR = "avatar";

    private final MinioClient minioClient;

    private final String bucketName;

    private final Path localAvatarDir;

    public FileStorageServiceImpl(
            MinioClient minioClient,
            @Value("${minio.bucket-name}") String bucketName,
            @Value("${file-storage.local-dir:./data/uploads}") String localDir) {
        this.minioClient = minioClient;
        this.bucketName = bucketName;
        this.localAvatarDir = Paths.get(localDir, AVATAR_DIR).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(localAvatarDir);
        } catch (IOException e) {
            log.warn("本地文件目录创建失败: {}", e.getMessage());
        }
    }

    @Override
    public String uploadAvatar(MultipartFile file) {
        validate(file);

        String extension = getExtension(file.getOriginalFilename());
        String name = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        String objectKey = AVATAR_DIR + "/" + name;

        // 1. 尝试 MinIO（架构规定：对象存储使用 MinIO / OSS）
        try (InputStream inputStream = file.getInputStream()) {
            ensureBucketExists();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            log.info("头像已上传至 MinIO: {}", objectKey);
            return AVATAR_URL_PREFIX + name;
        } catch (Exception e) {
            log.warn("MinIO 上传失败，降级为本地存储: {}", e.getMessage());
        }

        // 2. MinIO 不可用时降级本地磁盘
        try {
            Path target = localAvatarDir.resolve(name).normalize();
            if (!target.startsWith(localAvatarDir)) {
                throw new RuntimeException("非法文件名");
            }
            Files.copy(file.getInputStream(), target);
            log.info("头像已上传至本地目录: {}", target);
            return AVATAR_URL_PREFIX + name;
        } catch (IOException e) {
            throw new RuntimeException("头像上传失败：" + e.getMessage());
        }
    }

    @Override
    public Resource loadAvatar(String name) {
        if (!StringUtils.hasText(name) || !SAFE_NAME_PATTERN.matcher(name).matches()
                || name.contains("..")) {
            throw new RuntimeException("非法文件名");
        }

        // 先查本地降级目录
        Path localFile = localAvatarDir.resolve(name).normalize();
        if (localFile.startsWith(localAvatarDir) && Files.exists(localFile)) {
            return new FileSystemResource(localFile);
        }

        // 再查 MinIO
        try {
            GetObjectResponse response = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(AVATAR_DIR + "/" + name)
                    .build());
            return new InputStreamResource(response);
        } catch (Exception e) {
            throw new RuntimeException("文件不存在");
        }
    }

    @Override
    public String getContentType(String name) {
        String extension = getExtension(name);
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new RuntimeException("头像大小不能超过 2MB");
        }
        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("仅支持 jpg/png/webp 格式图片");
        }
    }

    private String getExtension(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private void ensureBucketExists() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }
}
