package com.selfdiscipline.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.FileMeta;
import com.selfdiscipline.mapper.FileMetaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/ai/document")
public class DocumentController {

    private static final Set<String> ALLOWED_EXT = Set.of("pdf", "docx", "doc", "txt", "md");

    @Value("${python-ai-service.url}")
    private String aiServiceUrl;

    @Value("${python-ai-service.token}")
    private String aiServiceToken;

    @Autowired
    private FileMetaMapper fileMetaMapper;

    private final RestTemplate restTemplate;

    public DocumentController() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(300_000);
        this.restTemplate = new RestTemplate(factory);
    }

    private long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal();
        }
        return 0L;
    }

    private long resolveUserId(Long fallback) {
        long userId = getUserId();
        if (userId == 0L && fallback != null && fallback > 0) {
            return fallback;
        }
        return userId;
    }

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @RequestParam(value = "userId", required = false) Long userIdParam) {
        if (file == null || file.isEmpty()) {
            return Result.error("文件为空");
        }
        String fileName = file.getOriginalFilename();
        String ext = "";
        if (fileName != null && fileName.contains(".")) {
            ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            return Result.error("仅支持 PDF、Word、TXT、MD 格式");
        }

        long userId = resolveUserId(userIdParam);

        // 先保存元数据，用自增ID作为知识库文档ID
        FileMeta meta = new FileMeta();
        meta.setUserId(userId);
        meta.setFileName(fileName);
        meta.setFileUrl(fileName);
        meta.setFileType(ext);
        meta.setFileSize(file.getSize());
        fileMetaMapper.insert(meta);

        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return fileName;
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);
            body.add("userId", String.valueOf(userId));
            body.add("docId", String.valueOf(meta.getId()));
            body.add("knowledgeBaseId", "default");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("X-Internal-Token", aiServiceToken);

            Map<String, Object> resp = restTemplate.postForObject(
                    aiServiceUrl + "/api/internal/rag/document/upload",
                    new HttpEntity<>(body, headers), Map.class);

            if (resp == null || !Boolean.TRUE.equals(resp.get("success"))) {
                throw new IllegalStateException("AI服务解析失败");
            }
            return Result.success(meta);
        } catch (Exception e) {
            fileMetaMapper.deleteById(meta.getId());
            return Result.error("文档解析失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result list() {
        List<FileMeta> list = fileMetaMapper.selectList(new LambdaQueryWrapper<FileMeta>()
                .eq(FileMeta::getUserId, getUserId())
                .orderByDesc(FileMeta::getId));
        return Result.success(list);
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        FileMeta meta = fileMetaMapper.selectById(id);
        if (meta == null || meta.getUserId() != getUserId()) {
            return Result.error("文档不存在");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Internal-Token", aiServiceToken);
            restTemplate.exchange(
                    aiServiceUrl + "/api/internal/rag/document/" + id
                            + "?userId=" + getUserId() + "&knowledgeBaseId=default",
                    HttpMethod.DELETE, new HttpEntity<>(headers), Map.class);
        } catch (Exception ignored) {
        }
        fileMetaMapper.deleteById(id);
        return Result.success("删除成功", null);
    }
}
