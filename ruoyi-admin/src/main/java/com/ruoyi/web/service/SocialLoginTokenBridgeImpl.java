package com.ruoyi.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.framework.web.service.UserDetailsServiceImpl;
import com.ruoyi.kb.auth.service.ISocialLoginTokenBridge;
import com.ruoyi.system.service.ISysUserService;

@Service
public class SocialLoginTokenBridgeImpl implements ISocialLoginTokenBridge {
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ISysUserService userService;

    @Override
    public String createTokenForUser(Long userId) {
        SysUser user = userService.selectUserById(userId);
        if (user == null) {
            throw new ServiceException("user not found");
        }
        if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            throw new ServiceException("user deleted");
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            throw new ServiceException("user disabled");
        }
        LoginUser loginUser = (LoginUser) userDetailsService.createLoginUser(user);
        return tokenService.createToken(loginUser);
    }

    @Override
    public void recordLoginSuccess(String username, String provider) {
        AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.LOGIN_SUCCESS,
            "social login via " + provider));
    }
}
