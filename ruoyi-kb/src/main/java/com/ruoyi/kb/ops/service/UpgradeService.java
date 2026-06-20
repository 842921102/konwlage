package com.ruoyi.kb.ops.service;

import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.kb.ops.domain.KbUpgradeRecord;

public interface UpgradeService {
    String getCurrentVersion();
    Map<String, Object> checkUpgradePackage(MultipartFile file);
    KbUpgradeRecord backupBeforeUpgrade(String username);
    Map<String, Object> executeUpgrade(Long recordId, String username);
    Map<String, Object> executeSqlMigration(String scriptName);
    Map<String, Object> rollback(Long recordId, String username);
    KbUpgradeRecord recordUpgradeLog(KbUpgradeRecord record);
    KbUpgradeRecord uploadUpgradePackage(MultipartFile file, String username);
}
