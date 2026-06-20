package com.ruoyi.kb.license.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.kb.license.service.LicenseService;

/**
 * License check interceptor placeholder.
 * Not registered globally in phase 3; wire in WebMvcConfigurer when enforcement is required.
 */
@Component
public class LicenseInterceptor {
    private static final Logger log = LoggerFactory.getLogger(LicenseInterceptor.class);

    @Autowired
    private LicenseService licenseService;

    public boolean preHandleStartup() {
        log.info("License startup check: {}", licenseService.getLicenseStatusMessage());
        return true;
    }

    public boolean preHandleAdminLogin() {
        if (!licenseService.checkExpire()) {
            log.warn("License expired on admin login");
        }
        return true;
    }

    public boolean preHandleAddUser(int count) {
        return licenseService.checkUserLimit(count);
    }

    public boolean preHandleAddSpace(int count) {
        return licenseService.checkSpaceLimit(count);
    }

    public boolean preHandleUploadDocument(int count) {
        return licenseService.checkDocumentLimit(count);
    }
}
