package com.ruoyi.kb.system.storage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import org.apache.commons.io.FilenameUtils;
import org.springframework.web.multipart.MultipartFile;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.HeadBucketRequest;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.COSObjectInputStream;
import com.qcloud.cos.model.GeneratePresignedUrlRequest;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.kb.system.domain.KbStorageConfig;

public final class TencentCosStorageHelper {
    private static final long PRESIGN_EXPIRE_MS = 3600_000L;

    private TencentCosStorageHelper() {
    }

    public static COSClient createClient(KbStorageConfig config) {
        COSCredentials cred = new BasicCOSCredentials(config.getCosSecretId(), config.getCosSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(config.getCosRegion()));
        return new COSClient(cred, clientConfig);
    }

    public static boolean testConnection(KbStorageConfig config) {
        if (!hasRequiredConfig(config)) {
            return false;
        }
        COSClient client = null;
        try {
            client = createClient(config);
            client.headBucket(new HeadBucketRequest(config.getCosBucket()));
            return true;
        } catch (CosClientException ex) {
            return false;
        } finally {
            shutdown(client);
        }
    }

    public static String upload(COSClient client, KbStorageConfig config, MultipartFile file) throws IOException {
        String objectKey = buildObjectKey(config, file);
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        if (StringUtils.isNotEmpty(file.getContentType())) {
            metadata.setContentType(file.getContentType());
        }
        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest request = new PutObjectRequest(config.getCosBucket(), objectKey, inputStream, metadata);
            client.putObject(request);
        }
        return KbStorageConstants.COS_PREFIX + objectKey;
    }

    public static String getAccessUrl(COSClient client, KbStorageConfig config, String objectKey) {
        Date expiration = new Date(System.currentTimeMillis() + PRESIGN_EXPIRE_MS);
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(config.getCosBucket(), objectKey, HttpMethodName.GET);
        request.setExpiration(expiration);
        URL url = client.generatePresignedUrl(request);
        return url != null ? url.toString() : null;
    }

    public static File downloadToTempFile(COSClient client, KbStorageConfig config, String objectKey, String originalExtension)
        throws IOException {
        String suffix = StringUtils.isNotEmpty(originalExtension) ? "." + originalExtension : ".tmp";
        File tempFile = File.createTempFile("kb-cos-", suffix);
        GetObjectRequest request = new GetObjectRequest(config.getCosBucket(), objectKey);
        COSObject cosObject = client.getObject(request);
        try (COSObjectInputStream inputStream = cosObject.getObjectContent()) {
            Files.copy(inputStream, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        tempFile.deleteOnExit();
        return tempFile;
    }

    public static boolean hasRequiredConfig(KbStorageConfig config) {
        return config != null
            && StringUtils.isNotEmpty(config.getCosSecretId())
            && StringUtils.isNotEmpty(config.getCosSecretKey())
            && StringUtils.isNotEmpty(config.getCosRegion())
            && StringUtils.isNotEmpty(config.getCosBucket());
    }

    public static void shutdown(COSClient client) {
        if (client != null) {
            client.shutdown();
        }
    }

    private static String buildObjectKey(KbStorageConfig config, MultipartFile file) {
        String prefix = normalizePrefix(config.getCosPathPrefix());
        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        String fileName = StringUtils.format("{}/{}.{}", DateUtils.datePath(), IdUtils.fastSimpleUUID(),
            StringUtils.isNotEmpty(extension) ? extension : "bin");
        return prefix + fileName;
    }

    private static String normalizePrefix(String prefix) {
        if (StringUtils.isEmpty(prefix)) {
            return "";
        }
        String normalized = prefix.replace("\\", "/");
        if (!normalized.endsWith("/")) {
            normalized = normalized + "/";
        }
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }
}
