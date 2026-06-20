package com.ruoyi.kb.feedback.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.mapper.KbIssueMapper;
import com.ruoyi.kb.feedback.service.IKbIssueService;
@Service
public class KbIssueServiceImpl implements IKbIssueService {
    @Autowired private KbIssueMapper kbIssueMapper;
    public KbIssue selectKbIssueById(Long id) { return kbIssueMapper.selectKbIssueById(id); }
    public List<KbIssue> selectKbIssueList(KbIssue q) { return kbIssueMapper.selectKbIssueList(q); }
    public int insertKbIssue(KbIssue e) { return kbIssueMapper.insertKbIssue(e); }
    public int updateKbIssue(KbIssue e) { return kbIssueMapper.updateKbIssue(e); }
    public int deleteKbIssueByIds(Long[] ids) { return kbIssueMapper.deleteKbIssueByIds(ids); }
}
