package com.ruoyi.kb.permission.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.audit.service.KbAuditService;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.mapper.KbDocumentMapper;
import com.ruoyi.kb.permission.domain.KbDocumentPermission;
import com.ruoyi.kb.permission.domain.PermissionTarget;
import com.ruoyi.kb.permission.mapper.KbDocumentPermissionMapper;
import com.ruoyi.kb.permission.mapper.KbPermissionUserMapper;

@Service
public class DocumentPermissionService {
    @Autowired
    private KbDocumentMapper documentMapper;
    @Autowired
    private KbDocumentPermissionMapper documentPermissionMapper;
    @Autowired
    private KbSpacePermissionService spacePermissionService;
    @Autowired
    private KbPermissionUserMapper permissionUserMapper;
    @Autowired
    private KbAuditService auditService;

    public boolean canView(Long userId, Long documentId) {
        return checkAction(userId, documentId, "view");
    }

    public boolean canDownload(Long userId, Long documentId) {
        return checkAction(userId, documentId, "download");
    }

    public boolean canAsk(Long userId, Long documentId) {
        return checkAction(userId, documentId, "ask");
    }

    public boolean canManage(Long userId, Long documentId) {
        return checkAction(userId, documentId, "manage");
    }

    public List<Long> getUserAccessibleDocumentIds(Long userId) {
        KbDocument query = new KbDocument();
        List<KbDocument> all = documentMapper.selectKbDocumentList(query);
        List<Long> ids = new ArrayList<>();
        for (KbDocument doc : all) {
            if (canView(userId, doc.getId())) {
                ids.add(doc.getId());
            }
        }
        return ids;
    }

    public List<Long> getUserAskableDocumentIds(Long userId, Long spaceId) {
        KbDocument query = new KbDocument();
        query.setSpaceId(spaceId);
        query.setPublishStatus("published");
        List<KbDocument> docs = documentMapper.selectKbDocumentList(query);
        List<Long> ids = new ArrayList<>();
        for (KbDocument doc : docs) {
            if (canAsk(userId, doc.getId())) {
                ids.add(doc.getId());
            }
        }
        return ids;
    }

    public List<KbDocumentPermission> listByDocumentId(Long documentId) {
        return documentPermissionMapper.selectByDocumentId(documentId);
    }

    @Transactional
    public void saveDocumentPermission(Long documentId, String permissionMode, List<PermissionTarget> targets,
                                       Long operatorId, String operatorName) {
        KbDocument doc = documentMapper.selectKbDocumentById(documentId);
        if (doc == null) {
            throw new IllegalArgumentException("document not found");
        }
        if (!canManage(operatorId, documentId) && !spacePermissionService.canManage(operatorId, doc.getSpaceId())
            && !operatorId.equals(resolveUploadUserId(doc))) {
            throw new IllegalStateException("permission denied");
        }
        String before = summarizePermission(doc);
        String mode = StringUtils.isEmpty(permissionMode) ? "inherit" : permissionMode;
        doc.setPermissionMode(mode);
        doc.setIsPublic("all".equals(mode) ? "1" : "0");
        doc.setUpdateBy(operatorName);
        documentMapper.updateKbDocument(doc);

        documentPermissionMapper.deleteByDocumentId(documentId);
        if ("custom".equals(mode) && targets != null) {
            for (PermissionTarget target : targets) {
                if (target == null || StringUtils.isEmpty(target.getPermissionType())) {
                    continue;
                }
                KbDocumentPermission row = new KbDocumentPermission();
                row.setDocumentId(documentId);
                row.setSpaceId(doc.getSpaceId());
                row.setPermissionType(target.getPermissionType());
                row.setTargetId(target.getTargetId());
                row.setCanView(defaultFlag(target.getCanView(), "1"));
                row.setCanDownload(defaultFlag(target.getCanDownload(), "1"));
                row.setCanAsk(defaultFlag(target.getCanAsk(), "1"));
                row.setCanManage(defaultFlag(target.getCanManage(), "0"));
                row.setCreateBy(operatorName);
                documentPermissionMapper.insertKbDocumentPermission(row);
            }
        }
        String after = summarizePermission(documentMapper.selectKbDocumentById(documentId));
        auditService.logPermissionChange("document", documentId, doc.getDocName(), operatorId, operatorName,
            before, after);
    }

    public void clearDocumentPermission(Long documentId) {
        documentPermissionMapper.deleteByDocumentId(documentId);
    }

    public String permissionModeLabel(String mode) {
        if (StringUtils.isEmpty(mode) || "inherit".equals(mode)) {
            return "\u7ee7\u627f\u77e5\u8bc6\u5e93\u6743\u9650";
        }
        if ("private".equals(mode)) {
            return "\u4ec5\u81ea\u5df1\u53ef\u89c1";
        }
        if ("all".equals(mode)) {
            return "\u6240\u6709\u4eba\u53ef\u89c1";
        }
        if ("custom".equals(mode)) {
            return "\u81ea\u5b9a\u4e49\u6743\u9650";
        }
        return mode;
    }

    public String visibleScopeLabel(KbDocument doc) {
        String mode = doc.getPermissionMode();
        if (StringUtils.isEmpty(mode) || "inherit".equals(mode)) {
            return "\u7ee7\u627f\u77e5\u8bc6\u5e93\u6743\u9650";
        }
        if ("private".equals(mode)) {
            return "\u4ec5\u81ea\u5df1\u53ef\u89c1";
        }
        if ("all".equals(mode)) {
            return "\u6240\u6709\u4eba\u53ef\u89c1";
        }
        if ("custom".equals(mode)) {
            List<KbDocumentPermission> rows = documentPermissionMapper.selectByDocumentId(doc.getId());
            if (rows.isEmpty()) {
                return "\u6307\u5b9a\u6388\u6743";
            }
            Set<String> types = rows.stream().map(KbDocumentPermission::getPermissionType).collect(Collectors.toSet());
            if (types.contains("dept")) {
                return "\u6307\u5b9a\u90e8\u95e8";
            }
            if (types.contains("role")) {
                return "\u6307\u5b9a\u89d2\u8272";
            }
            if (types.contains("user")) {
                return "\u6307\u5b9a\u4eba\u5458";
            }
            return "\u81ea\u5b9a\u4e49\u6743\u9650";
        }
        return mode;
    }

    private boolean checkAction(Long userId, Long documentId, String action) {
        if (spacePermissionService.isEnterpriseAdmin(userId)) {
            return true;
        }
        KbDocument doc = documentMapper.selectKbDocumentById(documentId);
        if (doc == null || !"0".equals(doc.getDelFlag())) {
            return false;
        }
        Long uploadUserId = resolveUploadUserId(doc);
        if (userId.equals(uploadUserId)) {
            return true;
        }
        String mode = StringUtils.isEmpty(doc.getPermissionMode()) ? "inherit" : doc.getPermissionMode();
        if ("all".equals(mode)) {
            return hasActionFlag(null, action, true, true, true, false);
        }
        if ("private".equals(mode)) {
            return false;
        }
        if ("inherit".equals(mode)) {
            return matchSpaceAction(userId, doc.getSpaceId(), action);
        }
        if ("custom".equals(mode)) {
            List<KbDocumentPermission> permissions = documentPermissionMapper.selectByDocumentId(documentId);
            if (permissions.isEmpty()) {
                return false;
            }
            return matchCustomPermission(userId, permissions, action);
        }
        return false;
    }

    private boolean matchSpaceAction(Long userId, Long spaceId, String action) {
        if ("view".equals(action) || "download".equals(action)) {
            return spacePermissionService.canView(userId, spaceId);
        }
        if ("ask".equals(action)) {
            return spacePermissionService.canAsk(userId, spaceId);
        }
        if ("manage".equals(action)) {
            return spacePermissionService.canManage(userId, spaceId);
        }
        return false;
    }

    private boolean matchCustomPermission(Long userId, List<KbDocumentPermission> permissions, String action) {
        Long deptId = resolveDeptId(userId);
        Set<Long> roleIds = resolveRoleIds(userId);
        for (KbDocumentPermission permission : permissions) {
            if (!matchesTarget(permission.getPermissionType(), permission.getTargetId(), userId, deptId, roleIds)) {
                continue;
            }
            if (hasActionFlag(permission, action,
                "1".equals(permission.getCanView()),
                "1".equals(permission.getCanDownload()),
                "1".equals(permission.getCanAsk()),
                "1".equals(permission.getCanManage()))) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesTarget(String type, Long targetId, Long userId, Long deptId, Set<Long> roleIds) {
        if ("all".equals(type)) {
            return true;
        }
        if ("user".equals(type)) {
            return userId.equals(targetId);
        }
        if ("dept".equals(type)) {
            return deptId != null && deptId.equals(targetId);
        }
        if ("role".equals(type)) {
            return roleIds.contains(targetId);
        }
        return false;
    }

    private boolean hasActionFlag(KbDocumentPermission permission, String action,
                                  boolean canView, boolean canDownload, boolean canAsk, boolean canManage) {
        if ("manage".equals(action)) {
            return canManage;
        }
        if ("download".equals(action)) {
            return canDownload || canManage;
        }
        if ("ask".equals(action)) {
            return canAsk || canManage;
        }
        return canView || canAsk || canManage;
    }

    private Long resolveUploadUserId(KbDocument doc) {
        if (doc.getUploadUserId() != null) {
            return doc.getUploadUserId();
        }
        return doc.getOwnerUserId();
    }

    private Long resolveDeptId(Long userId) {
        try {
            if (userId.equals(SecurityUtils.getUserId())) {
                return SecurityUtils.getDeptId();
            }
        } catch (Exception ignored) {
        }
        return permissionUserMapper.selectDeptIdByUserId(userId);
    }

    private Set<Long> resolveRoleIds(Long userId) {
        Set<Long> roleIds = new HashSet<>();
        try {
            if (userId.equals(SecurityUtils.getUserId()) && SecurityUtils.getLoginUser().getUser().getRoles() != null) {
                SecurityUtils.getLoginUser().getUser().getRoles().forEach(r -> roleIds.add(r.getRoleId()));
                return roleIds;
            }
        } catch (Exception ignored) {
        }
        List<Long> dbRoles = permissionUserMapper.selectRoleIdsByUserId(userId);
        if (dbRoles != null) {
            roleIds.addAll(dbRoles);
        }
        return roleIds;
    }

    private String defaultFlag(String value, String defaultValue) {
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    private String summarizePermission(KbDocument doc) {
        if (doc == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("mode=").append(doc.getPermissionMode());
        List<KbDocumentPermission> rows = documentPermissionMapper.selectByDocumentId(doc.getId());
        for (KbDocumentPermission row : rows) {
            sb.append(";").append(row.getPermissionType()).append(":").append(row.getTargetId())
                .append("[v=").append(row.getCanView()).append(",d=").append(row.getCanDownload())
                .append(",a=").append(row.getCanAsk()).append(",m=").append(row.getCanManage()).append("]");
        }
        return sb.toString();
    }
}
