package com.ruoyi.kb.feedback.mapper;
import java.util.List;
import com.ruoyi.kb.feedback.domain.KbIssue;
public interface KbIssueMapper {
    KbIssue selectKbIssueById(Long id);
    List<KbIssue> selectKbIssueList(KbIssue query);
    int insertKbIssue(KbIssue entity);
    int updateKbIssue(KbIssue entity);
    int deleteKbIssueById(Long id);
    int deleteKbIssueByIds(Long[] ids);
}
