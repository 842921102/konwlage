package com.ruoyi.kb.permission.service;



import java.util.ArrayList;

import java.util.HashSet;

import java.util.List;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.common.utils.SecurityUtils;

import com.ruoyi.common.utils.StringUtils;

import com.ruoyi.kb.audit.service.KbAuditService;

import com.ruoyi.kb.permission.domain.PermissionTarget;

import com.ruoyi.kb.permission.mapper.KbPermissionUserMapper;

import com.ruoyi.kb.space.domain.KbSpace;

import com.ruoyi.kb.space.domain.KbSpacePermission;

import com.ruoyi.kb.space.mapper.KbSpaceMapper;

import com.ruoyi.kb.space.mapper.KbSpacePermissionMapper;

import com.ruoyi.system.service.ISysMenuService;



@Service

public class KbSpacePermissionService {

    private static final String DOCUMENT_ADD_PERM = "kb:document:add";

    private static final String SPACE_LIST_PERM = "kb:space:list";

    @Autowired

    private KbSpacePermissionMapper permissionMapper;

    @Autowired

    private KbSpaceMapper spaceMapper;

    @Autowired

    private KbPermissionUserMapper permissionUserMapper;

    @Autowired

    private KbAuditService auditService;

    @Autowired

    private ISysMenuService menuService;



    public boolean canView(Long userId, Long spaceId) {

        return checkAction(userId, spaceId, "view");

    }



    public boolean canAsk(Long userId, Long spaceId) {

        return checkAction(userId, spaceId, "ask");

    }



    public boolean canUpload(Long userId, Long spaceId) {

        if (checkAction(userId, spaceId, "upload")) {

            return true;

        }

        return hasMenuPerm(userId, DOCUMENT_ADD_PERM) && canView(userId, spaceId);

    }



    public boolean canManage(Long userId, Long spaceId) {

        return checkAction(userId, spaceId, "manage");

    }



    /** @deprecated use canAsk/canView instead */

    public boolean canAccessSpace(Long userId, Long spaceId, String action) {

        if ("ask".equals(action)) {

            return canAsk(userId, spaceId);

        }

        if ("upload".equals(action)) {

            return canUpload(userId, spaceId);

        }

        if ("manage".equals(action)) {

            return canManage(userId, spaceId);

        }

        return canView(userId, spaceId);

    }



    public List<Long> getUserAccessibleSpaceIds(Long userId) {

        KbSpace query = new KbSpace();

        query.setStatus("0");

        List<KbSpace> all = spaceMapper.selectKbSpaceList(query);

        List<Long> ids = new ArrayList<>();

        for (KbSpace space : all) {

            if (canView(userId, space.getId())) {

                ids.add(space.getId());

            }

        }

        return ids;

    }



    public List<Long> getUserAskableSpaceIds(Long userId) {

        KbSpace query = new KbSpace();

        query.setStatus("0");

        List<KbSpace> all = spaceMapper.selectKbSpaceList(query);

        List<Long> ids = new ArrayList<>();

        for (KbSpace space : all) {

            if (canAsk(userId, space.getId())) {

                ids.add(space.getId());

            }

        }

        return ids;

    }



    public List<Long> getUserUploadableSpaceIds(Long userId) {

        KbSpace query = new KbSpace();

        query.setStatus("0");

        List<KbSpace> all = spaceMapper.selectKbSpaceList(query);

        List<Long> ids = new ArrayList<>();

        for (KbSpace space : all) {

            if (canUpload(userId, space.getId())) {

                ids.add(space.getId());

            }

        }

        return ids;

    }



    public boolean isSpaceOwner(Long userId, Long spaceId) {

        KbSpace space = spaceMapper.selectKbSpaceById(spaceId);

        return space != null && userId.equals(space.getOwnerUserId());

    }



    public void grantPermission(KbSpacePermission permission) {

        permissionMapper.insertKbSpacePermission(permission);

    }



    public void revokePermission(Long id) {

        permissionMapper.deleteKbSpacePermissionById(id);

    }



    public List<KbSpacePermission> listBySpaceId(Long spaceId) {

        KbSpacePermission query = new KbSpacePermission();

        query.setSpaceId(spaceId);

        return permissionMapper.selectKbSpacePermissionList(query);

    }



    @Transactional

    public void saveSpacePermissions(Long spaceId, List<PermissionTarget> targets, Long operatorId, String operatorName) {

        KbSpace space = spaceMapper.selectKbSpaceById(spaceId);

        if (space == null) {

            throw new IllegalArgumentException("知识空间不存在");

        }

        if (!canManage(operatorId, spaceId)) {

            throw new IllegalStateException("您暂无该知识空间的管理权限");

        }

        String before = summarizeSpacePermission(spaceId);

        List<KbSpacePermission> existing = listBySpaceId(spaceId);

        for (KbSpacePermission row : existing) {

            permissionMapper.deleteKbSpacePermissionById(row.getId());

        }

        if (targets != null) {

            for (PermissionTarget target : targets) {

                if (target == null || StringUtils.isEmpty(target.getPermissionType())) {

                    continue;

                }

                KbSpacePermission row = new KbSpacePermission();

                row.setSpaceId(spaceId);

                row.setPermissionType(target.getPermissionType());

                row.setTargetId(target.getTargetId());

                row.setCanView(defaultFlag(target.getCanView(), "1"));

                row.setCanAsk(defaultFlag(target.getCanAsk(), "1"));

                row.setCanUpload(defaultFlag(target.getCanUpload(), "0"));

                row.setCanManage(defaultFlag(target.getCanManage(), "0"));

                row.setCreateBy(operatorName);

                permissionMapper.insertKbSpacePermission(row);

            }

        }

        String after = summarizeSpacePermission(spaceId);

        auditService.logPermissionChange("space", spaceId, space.getSpaceName(), operatorId, operatorName, before, after);

    }



    public boolean isEnterpriseAdmin(Long userId) {

        if (SecurityUtils.isAdmin(userId)) {

            return true;

        }

        try {

            if (userId.equals(SecurityUtils.getUserId())) {

                return SecurityUtils.hasRole("admin") || SecurityUtils.hasRole("kb_admin");

            }

        } catch (Exception ignored) {

        }

        Set<Long> roleIds = resolveRoleIds(userId);

        return roleIds.contains(1L) || hasRoleKey(userId, "kb_admin");

    }



    public boolean isKbLibraryAdmin(Long userId) {

        return isEnterpriseAdmin(userId) || hasRoleKey(userId, "kb_library_admin");

    }



    public boolean canViewIssue(Long userId, Long spaceId, Long ownerUserId) {

        if (isEnterpriseAdmin(userId) || isKbLibraryAdmin(userId)) {

            return true;

        }

        if (userId.equals(ownerUserId)) {

            return true;

        }

        if (spaceId != null && isSpaceOwner(userId, spaceId)) {

            return true;

        }

        return false;

    }



    private boolean checkAction(Long userId, Long spaceId, String action) {

        if (isEnterpriseAdmin(userId)) {

            return true;

        }

        KbSpace space = spaceMapper.selectKbSpaceById(spaceId);

        if (space == null || !"0".equals(space.getStatus())) {

            return false;

        }

        if (userId.equals(space.getOwnerUserId())) {

            return true;

        }

        List<KbSpacePermission> permissions = listBySpaceId(spaceId);

        if (!permissions.isEmpty()) {

            if (matchPermission(userId, permissions, action, space.getVisibleScope())) {

                return true;

            }

            if (("view".equals(action) || "ask".equals(action))
                && "all".equals(space.getVisibleScope())
                && hasMenuPerm(userId, SPACE_LIST_PERM)) {

                return true;

            }

            return false;

        }

        if ("view".equals(action) || "ask".equals(action)) {

            if ("all".equals(space.getVisibleScope())) {

                return true;

            }

        }

        return false;

    }



    private boolean matchPermission(Long userId, List<KbSpacePermission> permissions, String action, String visibleScope) {

        Long deptId = resolveDeptId(userId);

        Set<Long> roleIds = resolveRoleIds(userId);

        for (KbSpacePermission permission : permissions) {

            if (!matchesTarget(permission, userId, deptId, roleIds, visibleScope)) {

                continue;

            }

            if (hasAction(permission, action)) {

                return true;

            }

        }

        return false;

    }



    private boolean matchesTarget(KbSpacePermission permission, Long userId, Long deptId, Set<Long> roleIds, String visibleScope) {

        String type = permission.getPermissionType();

        if ("all".equals(type)) {

            return true;

        }

        if ("user".equals(type)) {

            return userId.equals(permission.getTargetId());

        }

        if ("dept".equals(type)) {

            return deptId != null && deptId.equals(permission.getTargetId());

        }

        if ("role".equals(type)) {

            return roleIds.contains(permission.getTargetId());

        }

        return false;

    }



    private boolean hasAction(KbSpacePermission permission, String action) {

        if ("manage".equals(action)) {

            return "1".equals(permission.getCanManage());

        }

        if ("upload".equals(action)) {

            return "1".equals(permission.getCanUpload()) || "1".equals(permission.getCanManage());

        }

        if ("ask".equals(action)) {

            return "1".equals(permission.getCanAsk()) || "1".equals(permission.getCanManage());

        }

        return "1".equals(permission.getCanView()) || "1".equals(permission.getCanAsk()) || "1".equals(permission.getCanManage());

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

        List<Long> dbRoles = permissionUserMapper.selectRoleIdsByUserId(userId);

        if (dbRoles != null) {

            roleIds.addAll(dbRoles);

        }

        return roleIds;

    }



    private boolean hasMenuPerm(Long userId, String perm) {

        try {

            if (userId.equals(SecurityUtils.getUserId())) {

                Set<String> perms = SecurityUtils.getLoginUser().getPermissions();

                if (perms != null && (perms.contains(perm) || perms.contains("*:*:*"))) {

                    return true;

                }

            }

        } catch (Exception ignored) {

        }

        Set<String> perms = menuService.selectMenuPermsByUserId(userId);

        return perms != null && (perms.contains(perm) || perms.contains("*:*:*"));

    }



    private boolean hasRoleKey(Long userId, String roleKey) {

        try {

            if (userId.equals(SecurityUtils.getUserId())) {

                return SecurityUtils.hasRole(roleKey);

            }

        } catch (Exception ignored) {

        }

        return false;

    }



    private String defaultFlag(String value, String defaultValue) {

        return StringUtils.isEmpty(value) ? defaultValue : value;

    }



    private String summarizeSpacePermission(Long spaceId) {

        StringBuilder sb = new StringBuilder();

        for (KbSpacePermission row : listBySpaceId(spaceId)) {

            sb.append(row.getPermissionType()).append(":").append(row.getTargetId())

                .append("[v=").append(row.getCanView()).append(",a=").append(row.getCanAsk())

                .append(",u=").append(row.getCanUpload()).append(",m=").append(row.getCanManage()).append("];");

        }

        return sb.toString();

    }

}

