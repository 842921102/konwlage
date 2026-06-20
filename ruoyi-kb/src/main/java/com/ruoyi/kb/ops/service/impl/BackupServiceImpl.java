package com.ruoyi.kb.ops.service.impl;

import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.ops.domain.KbBackupRecord;
import com.ruoyi.kb.ops.mapper.KbBackupRecordMapper;
import com.ruoyi.kb.ops.service.BackupService;

@Service
public class BackupServiceImpl implements BackupService {
    private static final Logger log = LoggerFactory.getLogger(BackupServiceImpl.class);

    @Autowired
    private KbBackupRecordMapper backupRecordMapper;

    @Override
    public KbBackupRecord manualBackup(String backupScope, String username) {
        KbBackupRecord record = new KbBackupRecord();
        record.setBackupName("manual-" + System.currentTimeMillis());
        record.setBackupType("manual");
        record.setBackupScope(backupScope == null ? "all" : backupScope);
        record.setBackupStatus("running");
        record.setCreateBy(username);
        backupRecordMapper.insertKbBackupRecord(record);
        log.info("Manual backup started id={} scope={}", record.getId(), record.getBackupScope());
        record.setBackupStatus("success");
        record.setFileUrl("/backup/" + record.getBackupName() + ".zip");
        record.setFileSize(0L);
        record.setFailReason("");
        backupRecordMapper.updateKbBackupRecord(record);
        log.info("Manual backup finished id={} (reserved: real dump pending)", record.getId());
        return record;
    }

    @Override
    public KbBackupRecord restoreBackup(Long backupId, String username) {
        KbBackupRecord record = backupRecordMapper.selectKbBackupRecordById(backupId);
        if (record == null) {
            throw new IllegalArgumentException("Backup record not found");
        }
        log.info("Restore reserved backupId={} by={}", backupId, username);
        return record;
    }
}
