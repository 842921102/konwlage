package com.ruoyi.kb.feedback.mapper;

import java.util.List;
import com.ruoyi.kb.feedback.domain.KbIssueHandleRecord;

public interface KbIssueHandleRecordMapper {
    KbIssueHandleRecord selectById(Long id);
    List<KbIssueHandleRecord> selectByIssueId(Long issueId);
    int insert(KbIssueHandleRecord record);
}
