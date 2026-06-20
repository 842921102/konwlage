package com.ruoyi.kb.feedback.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.domain.KbIssueHandleRecord;

public interface IKbIssueHandleService {
    List<KbIssueHandleRecord> listByIssueId(Long issueId);
    KbIssue handleIssue(Long issueId, Map<String, Object> body, Long userId, String username);
    KbIssue createFromSearchNoResult(Long userId, String username, String keyword, Long spaceId);
    KbIssue createUserSubmit(Long userId, String username, KbIssue issue);
}
