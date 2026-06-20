package com.ruoyi.kb.analysis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kb.analysis.service.KbAnalysisService;

@RestController
@RequestMapping("/kb/analysis")
public class KbAnalysisController extends BaseController {
    @Autowired
    private KbAnalysisService analysisService;

    @PreAuthorize("@ss.hasPermi('kb:analysis:view')")
    @GetMapping("/overview")
    public AjaxResult overview() {
        return success(analysisService.getOverview(getUserId()));
    }

    @PreAuthorize("@ss.hasPermi('kb:analysis:view')")
    @GetMapping("/hot-questions")
    public AjaxResult hotQuestions() {
        return success(analysisService.getHotQuestions(getUserId(), 20));
    }

    @PreAuthorize("@ss.hasPermi('kb:analysis:view')")
    @GetMapping("/knowledge-gaps")
    public AjaxResult knowledgeGaps() {
        return success(analysisService.getKnowledgeGaps(getUserId(), 50));
    }

    @PreAuthorize("@ss.hasPermi('kb:analysis:view')")
    @GetMapping("/hot-documents")
    public AjaxResult hotDocuments() {
        return success(analysisService.getHotDocuments(getUserId(), 20));
    }

    @PreAuthorize("@ss.hasPermi('kb:analysis:view')")
    @GetMapping("/space-usage")
    public AjaxResult spaceUsage() {
        return success(analysisService.getSpaceUsage(getUserId(), 20));
    }
}
