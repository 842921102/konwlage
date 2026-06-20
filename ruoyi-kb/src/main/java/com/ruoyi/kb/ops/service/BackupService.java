package com.ruoyi.kb.ops.service;

import com.ruoyi.kb.ops.domain.KbBackupRecord;

public interface BackupService {
    KbBackupRecord manualBackup(String backupScope, String username);
    KbBackupRecord restoreBackup(Long backupId, String username);
}
