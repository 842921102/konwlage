package com.ruoyi.kb.feedback.service.impl;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.domain.KbIssueHandleRecord;
import com.ruoyi.kb.feedback.mapper.KbIssueHandleRecordMapper;
import com.ruoyi.kb.feedback.mapper.KbIssueMapper;
import com.ruoyi.kb.feedback.service.IKbIssueHandleService;
import com.ruoyi.kb.space.domain.KbFaq;
import com.ruoyi.kb.space.mapper.KbFaqMapper;

@Service
public class KbIssueHandleServiceImpl implements IKbIssueHandleService {
    @Autowired
    private KbIssueMapper issueMapper;
    @Autowired
    private KbIssueHandleRecordMapper recordMapper;
    @Autowired
    private KbFaqMapper faqMapper;

    @Override
    public List<KbIssueHandleRecord> listByIssueId(Long issueId) {
        return recordMapper.selectByIssueId(issueId);
    }

    @Override
    @Transactional
    public KbIssue handleIssue(Long issueId, Map<String, Object> body, Long userId, String username) {
        KbIssue issue = issueMapper.selectKbIssueById(issueId);
        if (issue == null) {
            throw new IllegalArgumentException("issue not found");
        }
        String handleType = body.get("handleType") != null ? body.get("handleType").toString() : "process";
        String handleContent = body.get("handleContent") != null ? body.get("handleContent").toString() : "";
        KbIssueHandleRecord record = new KbIssueHandleRecord();
        record.setIssueId(issueId);
        record.setHandleType(handleType);
        record.setHandleContent(handleContent);
        record.setHandlerUserId(userId);
        record.setHandlerName(username);

        if ("assign".equals(handleType) && body.get("ownerUserId") != null) {
            issue.setOwnerUserId(Long.valueOf(body.get("ownerUserId").toString()));
            issue.setStatus("processing");
        } else if ("process".equals(handleType)) {
            issue.setStatus("processing");
        } else if ("link_doc".equals(handleType) && body.get("relatedDocumentId") != null) {
            Long docId = Long.valueOf(body.get("relatedDocumentId").toString());
            issue.setRelatedDocumentId(docId);
            record.setRelatedDocumentId(docId);
            issue.setStatus("processing");
        } else if ("create_faq".equals(handleType)) {
            KbFaq faq = new KbFaq();
            faq.setSpaceId(issue.getSpaceId());
            faq.setQuestion(StringUtils.isNotEmpty(handleContent) ? handleContent : issue.getIssueTitle());
            faq.setAnswer(body.get("faqAnswer") != null ? body.get("faqAnswer").toString() : issue.getHandleResult());
            faq.setStatus("0");
            faq.setSortOrder(0);
            faq.setCreateBy(username);
            faqMapper.insertKbFaq(faq);
            issue.setRelatedFaqId(faq.getId());
            record.setRelatedFaqId(faq.getId());
            issue.setStatus("resolved");
            issue.setHandleResult(StringUtils.isNotEmpty(handleContent) ? handleContent : "FAQ created");
        } else if ("resolve".equals(handleType)) {
            issue.setStatus("resolved");
            issue.setHandleResult(handleContent);
        } else if ("close".equals(handleType)) {
            issue.setStatus("closed");
            issue.setHandleResult(handleContent);
        } else if (body.get("status") != null) {
            issue.setStatus(body.get("status").toString());
            if (StringUtils.isNotEmpty(handleContent)) {
                issue.setHandleResult(handleContent);
            }
        }
        if (body.get("handleResult") != null) {
            issue.setHandleResult(body.get("handleResult").toString());
        }
        issue.setUpdateBy(username);
        issueMapper.updateKbIssue(issue);
        recordMapper.insert(record);
        return issue;
    }

    @Override
    public KbIssue createFromSearchNoResult(Long userId, String username, String keyword, Long spaceId) {
        KbIssue issue = new KbIssue();
        issue.setIssueTitle("search no result: " + StringUtils.substring(keyword, 0, 100));
        issue.setIssueContent("keyword=" + keyword);
        issue.setSourceType("search_no_result");
        issue.setSpaceId(spaceId);
        issue.setOwnerUserId(userId);
        issue.setPriority("normal");
        issue.setStatus("pending");
        issue.setCreateBy(username);
        issueMapper.insertKbIssue(issue);
        return issue;
    }

    @Override
    public KbIssue createUserSubmit(Long userId, String username, KbIssue issue) {
        issue.setSourceType(StringUtils.isEmpty(issue.getSourceType()) ? "user_submit" : issue.getSourceType());
        issue.setOwnerUserId(userId);
        issue.setStatus("pending");
        issue.setCreateBy(username);
        issueMapper.insertKbIssue(issue);
        return issue;
    }
}
