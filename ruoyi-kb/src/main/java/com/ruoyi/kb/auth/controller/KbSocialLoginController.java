package com.ruoyi.kb.auth.controller;

import java.io.IOException;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.kb.auth.domain.KbUserSocialBind;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;
import com.ruoyi.kb.auth.service.SocialLoginService;

@RestController
@RequestMapping("/kb/auth")
public class KbSocialLoginController extends BaseController {
    @Autowired
    private SocialLoginService socialLoginService;

    @Anonymous
    @GetMapping("/providers")
    public AjaxResult providers() {
        return success(socialLoginService.listEmployeeProviders());
    }

    @Anonymous
    @GetMapping("/{provider}/login")
    public AjaxResult login(@PathVariable String provider) {
        return success(socialLoginService.getLoginUrl(provider));
    }

    @Anonymous
    @GetMapping("/{provider}/callback")
    public void callback(@PathVariable String provider,
                         @RequestParam(required = false) String code,
                         @RequestParam(required = false) String state,
                         @RequestParam(required = false, defaultValue = "false") boolean json,
                         HttpServletResponse response) throws IOException {
        try {
            if (json) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(com.alibaba.fastjson2.JSON.toJSONString(
                    AjaxResult.success(socialLoginService.handleCallbackJson(provider, code, state))));
                return;
            }
            String redirect = socialLoginService.handleCallback(provider, code, state);
            response.sendRedirect(redirect);
        } catch (ServiceException e) {
            String msg = e.getMessage();
            if (json) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(com.alibaba.fastjson2.JSON.toJSONString(AjaxResult.error(msg)));
                return;
            }
            response.sendRedirect(socialLoginService.getFrontendErrorUrl(msg));
        }
    }

    @PostMapping("/{provider}/bind")
    public AjaxResult bind(@PathVariable String provider, @RequestBody Map<String, Object> body) {
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider(provider);
        info.setOpenId(String.valueOf(body.get("openId")));
        if (body.get("mobile") != null) {
            info.setMobile(body.get("mobile").toString());
        }
        if (body.get("nickname") != null) {
            info.setNickname(body.get("nickname").toString());
        }
        Long userId = body.get("userId") != null ? Long.valueOf(body.get("userId").toString()) : getUserId();
        socialLoginService.bindUser(provider, info, userId, getUsername());
        return success();
    }

    @PostMapping("/{provider}/unbind")
    public AjaxResult unbind(@PathVariable String provider) {
        socialLoginService.unbindUser(provider, getUserId(), getUsername());
        return success();
    }

    @GetMapping("/bind/list")
    public AjaxResult bindList() {
        return success(socialLoginService.listUserBinds(getUserId()));
    }
}
