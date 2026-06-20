package com.ruoyi.kb.ops.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.kb.ops.domain.KbSchemaVersion;
import com.ruoyi.kb.ops.domain.KbUpgradeRecord;
import com.ruoyi.kb.ops.domain.KbVersionInfo;
import com.ruoyi.kb.ops.mapper.KbSchemaVersionMapper;
import com.ruoyi.kb.ops.mapper.KbUpgradeRecordMapper;
import com.ruoyi.kb.ops.mapper.KbVersionInfoMapper;
import com.ruoyi.kb.ops.service.UpgradeService;

@Service
public class UpgradeServiceImpl implements UpgradeService {
    private static final Logger log = LoggerFactory.getLogger(UpgradeServiceImpl.class);

    @Autowired
    private KbVersionInfoMapper versionInfoMapper;
    @Autowired
    private KbUpgradeRecordMapper upgradeRecordMapper;
    @Autowired
    private KbSchemaVersionMapper schemaVersionMapper;

    @Override
    public String getCurrentVersion() {
        KbVersionInfo info = versionInfoMapper.selectCurrentKbVersionInfo();
        return info != null ? info.getCurrentVersion() : "v1.0.0";
    }

    @Override
    public Map<String, Object> checkUpgradePackage(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", file != null && !file.isEmpty());
        result.put("message", "Package validation reserved (mock pass)");
        result.put("fromVersion", getCurrentVersion());
        result.put("toVersion", "v1.0.1");
        return result;
    }

    @Override
    public KbUpgradeRecord backupBeforeUpgrade(String username) {
        KbUpgradeRecord record = new KbUpgradeRecord();
        record.setFromVersion(getCurrentVersion());
        record.setToVersion("pending");
        record.setUpgradeType("manual");
        record.setUpgradeStatus("pending");
        record.setBackupPath("/backup/pre-upgrade-" + System.currentTimeMillis() + ".zip");
        record.setOperator(username);
        record.setStartTime(new Date());
        upgradeRecordMapper.insertKbUpgradeRecord(record);
        return record;
    }

    @Override
    public Map<String, Object> executeUpgrade(Long recordId, String username) {
        KbUpgradeRecord record = upgradeRecordMapper.selectKbUpgradeRecordById(recordId);
        Map<String, Object> result = new HashMap<>();
        if (record == null) {
            result.put("success", false);
            result.put("message", "Upgrade record not found");
            return result;
        }
        record.setUpgradeStatus("running");
        record.setOperator(username);
        upgradeRecordMapper.updateKbUpgradeRecord(record);
        log.info("Execute upgrade reserved recordId={}", recordId);
        record.setUpgradeStatus("success");
        record.setFinishTime(new Date());
        upgradeRecordMapper.updateKbUpgradeRecord(record);
        result.put("success", true);
        result.put("message", "Upgrade execution reserved (mock success)");
        return result;
    }

    @Override
    public Map<String, Object> executeSqlMigration(String scriptName) {
        Map<String, Object> result = new HashMap<>();
        KbSchemaVersion existing = schemaVersionMapper.selectByScriptName(scriptName);
        if (existing != null && "success".equals(existing.getExecuteStatus())) {
            result.put("skipped", true);
            result.put("message", "Script already executed");
            return result;
        }
        KbSchemaVersion version = new KbSchemaVersion();
        version.setVersionNo(getCurrentVersion());
        version.setScriptName(scriptName);
        version.setExecuteStatus("success");
        version.setExecuteTime(new Date());
        version.setRemark("reserved migration");
        schemaVersionMapper.insertKbSchemaVersion(version);
        result.put("success", true);
        result.put("message", "SQL migration reserved (mock success)");
        return result;
    }

    @Override
    public Map<String, Object> rollback(Long recordId, String username) {
        Map<String, Object> result = new HashMap<>();
        KbUpgradeRecord record = upgradeRecordMapper.selectKbUpgradeRecordById(recordId);
        if (record != null) {
            record.setUpgradeStatus("rollback");
            record.setOperator(username);
            record.setFinishTime(new Date());
            upgradeRecordMapper.updateKbUpgradeRecord(record);
        }
        result.put("success", true);
        result.put("message", "Rollback reserved (mock success)");
        return result;
    }

    @Override
    public KbUpgradeRecord recordUpgradeLog(KbUpgradeRecord record) {
        if (record.getCreateTime() == null) {
            record.setCreateTime(new Date());
        }
        upgradeRecordMapper.insertKbUpgradeRecord(record);
        return record;
    }

    @Override
    public KbUpgradeRecord uploadUpgradePackage(MultipartFile file, String username) {
        try {
            String path = FileUploadUtils.upload(RuoYiConfig.getUploadPath(), file);
            KbUpgradeRecord record = new KbUpgradeRecord();
            record.setFromVersion(getCurrentVersion());
            record.setToVersion("pending");
            record.setUpgradeType("offline");
            record.setPackageName(file.getOriginalFilename());
            record.setPackagePath(path);
            record.setUpgradeStatus("pending");
            record.setOperator(username);
            record.setStartTime(new Date());
            upgradeRecordMapper.insertKbUpgradeRecord(record);
            return record;
        } catch (Exception e) {
            throw new RuntimeException("Upload upgrade package failed: " + e.getMessage(), e);
        }
    }
}
