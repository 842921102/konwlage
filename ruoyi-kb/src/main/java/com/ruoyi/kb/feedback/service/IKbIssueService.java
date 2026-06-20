package com.ruoyi.kb.feedback.service;
import java.util.List;
import com.ruoyi.kb.feedback.domain.KbIssue;
public interface IKbIssueService {
    KbIssue selectKbIssueById(Long id);
    List<KbIssue> selectKbIssueList(KbIssue query);
    int insertKbIssue(KbIssue entity);
    int updateKbIssue(KbIssue entity);
    int deleteKbIssueByIds(Long[] ids);
}
