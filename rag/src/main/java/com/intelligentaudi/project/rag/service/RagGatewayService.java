package com.intelligentaudi.project.rag.service;

import com.intelligentaudi.project.common.constant.MessageConstant;
import com.intelligentaudi.project.common.exception.BaseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class RagGatewayService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Set<String> SUPPORTED_FILE_SUFFIXES =
            new HashSet<>(Arrays.asList(".txt", ".md", ".pdf", ".docx"));

    @Autowired
    private RestTemplate restTemplate;

    @Value("${rag.python.base-url:http://127.0.0.1:18081}")
    private String ragPythonBaseUrl;

    public Map<String, Object> query(String question,
                                     Integer topK,
                                     Long userId,
                                     String role,
                                     Long departmentId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("question", question);
        payload.put("top_k", topK == null ? 5 : topK);
        payload.put("user_id", userId == null ? null : String.valueOf(userId));
        payload.put("role", role);
        payload.put("department", departmentId == null ? null : String.valueOf(departmentId));
        return postJson("/rag/query", payload);
    }

    public Map<String, Object> ingest(MultipartFile file,
                                      String title,
                                      String docId,
                                      String roles,
                                      String departments,
                                      Boolean overwrite) {
        if (file == null || file.isEmpty()) {
            throw new BaseException(MessageConstant.RAG_UPLOAD_FILE_EMPTY);
        }
        validateSupportedFile(file.getOriginalFilename());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        try {
            body.add("file", new NamedByteArrayResource(file.getBytes(), file.getOriginalFilename()));
        } catch (IOException e) {
            throw new BaseException(MessageConstant.RAG_READ_UPLOAD_FILE_FAILED_PREFIX + e.getMessage());
        }
        if (title != null && !title.trim().isEmpty()) {
            body.add("title", title.trim());
        }
        if (docId != null && !docId.trim().isEmpty()) {
            body.add("doc_id", docId.trim());
        }
        if (roles != null && !roles.trim().isEmpty()) {
            body.add("roles", roles.trim());
        }
        if (departments != null && !departments.trim().isEmpty()) {
            body.add("departments", departments.trim());
        }
        body.add("overwrite", overwrite == null || overwrite);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        return exchange("/rag/ingest", requestEntity, HttpMethod.POST);
    }

    public Map<String, Object> deleteDoc(String docId) {
        HttpEntity<Void> requestEntity = new HttpEntity<>(new HttpHeaders());
        return exchange("/rag/doc/" + docId, requestEntity, HttpMethod.DELETE);
    }

    public Map<String, Object> health() {
        HttpEntity<Void> requestEntity = new HttpEntity<>(new HttpHeaders());
        return exchange("/rag/health", requestEntity, HttpMethod.GET);
    }

    private Map<String, Object> postJson(String path, Map<String, Object> payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
        return exchange(path, requestEntity, HttpMethod.POST);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> exchange(String path, HttpEntity<?> requestEntity, HttpMethod method) {
        try {
            ResponseEntity<Map> responseEntity = restTemplate.exchange(buildUrl(path), method, requestEntity, Map.class);
            Map body = responseEntity.getBody();
            if (body == null) {
                return Collections.emptyMap();
            }
            return (Map<String, Object>) body;
        } catch (HttpStatusCodeException e) {
            throw new BaseException(MessageConstant.RAG_SERVICE_FAILED_PREFIX + extractErrorMessage(e));
        } catch (Exception e) {
            throw new BaseException(MessageConstant.RAG_SERVICE_UNAVAILABLE_PREFIX + e.getMessage());
        }
    }

    private void validateSupportedFile(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new BaseException("文件名不能为空");
        }
        String lowerFilename = filename.toLowerCase(Locale.ROOT);
        boolean supported = SUPPORTED_FILE_SUFFIXES.stream().anyMatch(lowerFilename::endsWith);
        if (!supported) {
            throw new BaseException("仅支持上传 .txt、.md、.pdf、.docx 格式的文档");
        }
    }

    private String extractErrorMessage(HttpStatusCodeException e) {
        String body = e.getResponseBodyAsString();
        if (body != null && !body.trim().isEmpty()) {
            try {
                Map<String, Object> errorBody = OBJECT_MAPPER.readValue(body, new TypeReference<Map<String, Object>>() {
                });
                Object detail = errorBody.get("detail");
                if (detail != null && !String.valueOf(detail).trim().isEmpty()) {
                    return String.valueOf(detail);
                }
                Object message = errorBody.get("message");
                if (message != null && !String.valueOf(message).trim().isEmpty()) {
                    return String.valueOf(message);
                }
            } catch (Exception ignored) {
                return body;
            }
            return body;
        }
        return e.getStatusCode() + " " + e.getStatusText();
    }

    private String buildUrl(String path) {
        String base = ragPythonBaseUrl == null ? "" : ragPythonBaseUrl.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return path.startsWith("/") ? base + path : base + "/" + path;
    }

    private static class NamedByteArrayResource extends ByteArrayResource {
        private final String filename;

        private NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename == null ? "upload.bin" : filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
