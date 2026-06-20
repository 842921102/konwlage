package com.ruoyi.kb.system.storage;

import java.io.File;
import org.springframework.web.multipart.MultipartFile;

public interface IKbFileStorageService {
    String upload(MultipartFile file);

    File resolveAsLocalFile(String fileUrl);

    String getAccessUrl(String fileUrl);

    boolean testConnection();
}
