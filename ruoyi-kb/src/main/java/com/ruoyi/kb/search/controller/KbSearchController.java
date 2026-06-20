package com.ruoyi.kb.search.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.kb.portal.service.IKbPortalService;

@RestController
@RequestMapping("/kb/search")
public class KbSearchController extends BaseController {
    @Autowired
    private IKbPortalService portalService;

    @GetMapping
    public AjaxResult search(@RequestParam String keyword,
                             @RequestParam(required = false) Long spaceId,
                             @RequestParam(required = false, defaultValue = "all") String searchType) {
        String type = searchType;
        if ("document".equals(searchType)) {
            type = "file";
        } else if ("chat".equals(searchType)) {
            type = "qa";
        }
        return success(portalService.search(keyword, spaceId, type, getUserId()));
    }
}
