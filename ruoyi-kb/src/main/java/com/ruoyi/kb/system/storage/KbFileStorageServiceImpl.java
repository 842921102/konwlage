package com.ruoyi.kb.system.storage;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.qcloud.cos.COSClient;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.system.domain.KbStorageConfig;
import com.ruoyi.kb.system.service.IKbStorageConfigService;

@Service
public class KbFileStorageServiceImpl implements IKbFileStorageService {
    private static final Set<String> DEFAULT_TYPES = new HashSet<>(Arrays.asList("pdf", "docx", "txt", "md"));

    @Autowired
    private IKbStorageConfigService storageConfigService;

    @Override
    public String upload(MultipartFile file) {
        KbStorageConfig config = storageConfigService.getActiveConfig();
        validateFile(file, config);
        if ("cos".equalsIgnoreCase(config.getStorageType())) {
            return uploadToCos(file, config);
        }
        return uploadToLocal(file);
    }

    @Override
    public File resolveAsLocalFile(String fileUrl) {
        if (KbStorageConstants.isCosPath(fileUrl)) {
            KbStorageConfig config = storageConfigService.getActiveConfig();
            if (!TencentCosStorageHelper.hasRequiredConfig(config)) {
                throw new DifyException("Tencent COS config is incomplete");
            }
            COSClient client = null;
            try {
                client = TencentCosStorageHelper.createClient(config);
                String objectKey = KbStorageConstants.cosObjectKey(fileUrl);
                String extension = FilenameUtils.getExtension(objectKey);
                return TencentCosStorageHelper.downloadToTempFile(client, config, objectKey, extension);
            } catch (IOException e) {
                throw new DifyException("Failed to download file from Tencent COS: " + e.getMessage(), e);
            } finally {
                TencentCosStorageHelper.shutdown(client);
            }
        }
        String localPath = com.ruoyi.common.config.RuoYiConfig.getProfile()
            + StringUtils.substringAfter(fileUrl, com.ruoyi.common.constant.Constants.RESOURCE_PREFIX);
        File file = new File(localPath);
        if (!file.exists()) {
            throw new DifyException("Local file does not exist");
        }
        return file;
    }

    @Override
    public String getAccessUrl(String fileUrl) {
        if (!KbStorageConstants.isCosPath(fileUrl)) {
            return fileUrl;
        }
        KbStorageConfig config = storageConfigService.getActiveConfig();
        if (!TencentCosStorageHelper.hasRequiredConfig(config)) {
            return fileUrl;
        }
        COSClient client = null;
        try {
            client = TencentCosStorageHelper.createClient(config);
            return TencentCosStorageHelper.getAccessUrl(client, config, KbStorageConstants.cosObjectKey(fileUrl));
        } finally {
            TencentCosStorageHelper.shutdown(client);
        }
    }

    @Override
    public boolean testConnection() {
        KbStorageConfig config = storageConfigService.getActiveConfig();
        if ("cos".equalsIgnoreCase(config.getStorageType())) {
            return TencentCosStorageHelper.testConnection(config);
        }
        if ("minio".equalsIgnoreCase(config.getStorageType())) {
            return StringUtils.isNotEmpty(config.getMinioEndpoint()) && StringUtils.isNotEmpty(config.getMinioBucket());
        }
        File dir = new File(StringUtils.isNotEmpty(config.getLocalPath()) ? config.getLocalPath() : "/upload");
        return dir.exists() || dir.mkdirs();
    }

    private String uploadToLocal(MultipartFile file) {
        try {
            return FileUploadUtils.upload(com.ruoyi.common.config.RuoYiConfig.getUploadPath(), file);
        } catch (Exception e) {
            throw new DifyException("Local upload failed: " + e.getMessage(), e);
        }
    }

    private String uploadToCos(MultipartFile file, KbStorageConfig config) {
        if (!TencentCosStorageHelper.hasRequiredConfig(config)) {
            throw new DifyException("Tencent COS config is incomplete");
        }
        COSClient client = null;
        try {
            client = TencentCosStorageHelper.createClient(config);
            return TencentCosStorageHelper.upload(client, config, file);
        } catch (IOException e) {
            throw new DifyException("Tencent COS upload failed: " + e.getMessage(), e);
        } finally {
            TencentCosStorageHelper.shutdown(client);
        }
    }

    private void validateFile(MultipartFile file, KbStorageConfig config) {
        long maxSize = config.getMaxFileSize() != null && config.getMaxFileSize() > 0
            ? config.getMaxFileSize() : FileUploadUtils.DEFAULT_MAX_SIZE;
        if (file.getSize() > maxSize) {
            throw new DifyException("File exceeds size limit (" + (maxSize / 1024 / 1024) + " MB)");
        }
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        Set<String> allowed = resolveAllowedTypes(config.getAllowFileTypes());
        if (!allowed.contains(StringUtils.lowerCase(extension))) {
            throw new DifyException("Unsupported file type. Allowed: " + String.join(", ", allowed));
        }
    }

    private Set<String> resolveAllowedTypes(String allowFileTypes) {
        if (StringUtils.isEmpty(allowFileTypes)) {
            return DEFAULT_TYPES;
        }
        Set<String> types = new HashSet<>();
        for (String item : allowFileTypes.split(",")) {
            if (StringUtils.isNotEmpty(item)) {
                types.add(item.trim().toLowerCase());
            }
        }
        return types.isEmpty() ? DEFAULT_TYPES : types;
    }
}
