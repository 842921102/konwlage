package com.ruoyi.kb.license.aspect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.kb.license.annotation.LicenseCheck;
import com.ruoyi.kb.license.service.LicenseService;
import jakarta.annotation.PostConstruct;

/**
 * License check aspect placeholder without AOP dependency.
 * Wire {@link LicenseCheck} handling here when spring-aop is enabled on ruoyi-kb.
 */
@Component
public class LicenseAspect {
    private static final Logger log = LoggerFactory.getLogger(LicenseAspect.class);

    @Autowired
    private LicenseService licenseService;

    @PostConstruct
    public void checkOnStartup() {
        log.info("License startup check: {}", licenseService.getLicenseStatusMessage());
    }

    public void beforeLicensedOperation(String checkType) {
        if (!licenseService.checkExpire()) {
            log.warn("License check failed type={} message={}", checkType, licenseService.getLicenseStatusMessage());
        }
    }

    public void checkOnAdminLogin() {
        if (!licenseService.checkExpire()) {
            log.warn("Admin login license warning: {}", licenseService.getLicenseStatusMessage());
        }
    }

    public void checkBeforeAddUser(int currentUserCount) {
        if (!licenseService.checkUserLimit(currentUserCount)) {
            log.warn("User limit reached count={}", currentUserCount);
        }
    }

    public void checkBeforeAddSpace(int currentSpaceCount) {
        if (!licenseService.checkSpaceLimit(currentSpaceCount)) {
            log.warn("Space limit reached count={}", currentSpaceCount);
        }
    }

    public void checkBeforeUploadDocument(int currentDocCount) {
        if (!licenseService.checkDocumentLimit(currentDocCount)) {
            log.warn("Document limit reached count={}", currentDocCount);
        }
    }
}
