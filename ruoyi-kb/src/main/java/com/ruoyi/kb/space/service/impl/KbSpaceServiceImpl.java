package com.ruoyi.kb.space.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.dify.service.DifyService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.portal.mapper.KbPortalMapper;
import com.ruoyi.kb.space.domain.KbSpace;
import com.ruoyi.kb.space.mapper.KbSpaceMapper;
import com.ruoyi.kb.space.service.IKbSpaceService;

@Service
public class KbSpaceServiceImpl implements IKbSpaceService {
    private static final Logger log = LoggerFactory.getLogger(KbSpaceServiceImpl.class);

    @Autowired
    private KbSpaceMapper kbSpaceMapper;
    @Autowired
    private DifyService difyService;
    @Autowired
    private KbSpacePermissionService permissionService;
    @Autowired
    private KbPortalMapper portalMapper;

    @Override
    public KbSpace selectKbSpaceById(Long id) {
        return kbSpaceMapper.selectKbSpaceById(id);
    }

    @Override
    public List<KbSpace> selectKbSpaceList(KbSpace q) {
        return kbSpaceMapper.selectKbSpaceList(q);
    }

    @Override
    public List<KbSpace> selectKbSpaceListForUser(Long userId, KbSpace q) {
        if (permissionService.isEnterpriseAdmin(userId)) {
            return kbSpaceMapper.selectKbSpaceList(q);
        }
        List<Long> ids = permissionService.getUserAccessibleSpaceIds(userId);
        List<KbSpace> all = kbSpaceMapper.selectKbSpaceList(q);
        List<KbSpace> filtered = new ArrayList<>();
        for (KbSpace space : all) {
            if (ids.contains(space.getId())) {
                filtered.add(space);
            }
        }
        return filtered;
    }

    @Override
    public List<KbSpace> selectKbSpaceListForUpload(Long userId, KbSpace q) {
        if (permissionService.isEnterpriseAdmin(userId)) {
            return kbSpaceMapper.selectKbSpaceList(q);
        }
        List<Long> ids = permissionService.getUserUploadableSpaceIds(userId);
        List<KbSpace> all = kbSpaceMapper.selectKbSpaceList(q);
        List<KbSpace> filtered = new ArrayList<>();
        for (KbSpace space : all) {
            if (ids.contains(space.getId())) {
                filtered.add(space);
            }
        }
        return filtered;
    }

    @Override
    public int insertKbSpace(KbSpace entity) {
        if (entity.getSyncStatus() == null) {
            entity.setSyncStatus("none");
        }
        if (entity.getStatus() == null) {
            entity.setStatus("0");
        }
        if (entity.getVisibleScope() == null) {
            entity.setVisibleScope("all");
        }
        return kbSpaceMapper.insertKbSpace(entity);
    }

    @Override
    public int insertKbSpaceWithDify(KbSpace entity, boolean syncDify) {
        entity.setSyncStatus("none");
        int rows = insertKbSpace(entity);
        if (syncDify) {
            doSyncToDify(entity);
            kbSpaceMapper.updateKbSpace(entity);
        }
        return rows;
    }

    @Override
    public int updateKbSpace(KbSpace entity) {
        return kbSpaceMapper.updateKbSpace(entity);
    }

    @Override
    public int deleteKbSpaceByIds(Long[] ids) {
        return kbSpaceMapper.deleteKbSpaceByIds(ids);
    }

    @Override
    public Map<String, Object> syncToDify(Long spaceId, String username) {
        KbSpace space = kbSpaceMapper.selectKbSpaceById(spaceId);
        if (space == null) {
            throw new DifyException("知识空间不存在");
        }
        if (!difyService.isConfigured()) {
            throw new DifyException("请先配置 AI 引擎");
        }
        doSyncToDify(space);
        space.setUpdateBy(username);
        kbSpaceMapper.updateKbSpace(space);
        Map<String, Object> result = new HashMap<>();
        result.put("syncStatus", space.getSyncStatus());
        result.put("difyDatasetId", space.getDifyDatasetId());
        result.put("syncError", space.getSyncError());
        result.put("syncTime", space.getSyncTime());
        return result;
    }

    @Override
    public List<KbSpace> listAccessibleSpaces(Long userId) {
        List<Long> ids = permissionService.getUserAccessibleSpaceIds(userId);
        List<KbSpace> spaces = new ArrayList<>();
        for (Long id : ids) {
            KbSpace space = kbSpaceMapper.selectKbSpaceById(id);
            if (space != null) {
                spaces.add(space);
            }
        }
        return spaces;
    }

    @Override
    public List<KbSpace> listAskableSpaces(Long userId) {
        List<Long> ids = permissionService.getUserAskableSpaceIds(userId);
        List<KbSpace> spaces = new ArrayList<>();
        for (Long id : ids) {
            KbSpace space = kbSpaceMapper.selectKbSpaceById(id);
            if (space != null) {
                spaces.add(space);
            }
        }
        return spaces;
    }

    @Override
    public List<Map<String, Object>> listAccessibleSpacesWithMeta(Long userId) {
        return portalMapper.selectSpacesWithDocCount(permissionService.getUserAccessibleSpaceIds(userId));
    }

    @Override
    public List<Map<String, Object>> listAskableSpacesWithMeta(Long userId) {
        return portalMapper.selectSpacesWithDocCount(permissionService.getUserAskableSpaceIds(userId));
    }

    @Override
    public Map<String, Object> getSpacePermissionsForUser(Long userId, Long spaceId) {
        Map<String, Object> perms = new HashMap<>();
        perms.put("canView", permissionService.canView(userId, spaceId));
        perms.put("canAsk", permissionService.canAsk(userId, spaceId));
        perms.put("canUpload", permissionService.canUpload(userId, spaceId));
        perms.put("canManage", permissionService.canManage(userId, spaceId));
        return perms;
    }

    private void doSyncToDify(KbSpace space) {
        try {
            if (StringUtils.isNotEmpty(space.getDifyDatasetId())) {
                space.setSyncStatus("success");
                space.setSyncError("");
                space.setSyncTime(new Date());
                log.info("Space already synced spaceId={} datasetId={}", space.getId(), space.getDifyDatasetId());
                return;
            }
            Map<String, Object> result = difyService.createDataset(space.getSpaceName(), space.getSpaceDesc());
            space.setDifyDatasetId(String.valueOf(result.get("datasetId")));
            space.setSyncStatus("success");
            space.setSyncError("");
            space.setSyncTime(new Date());
            log.info("Dify dataset created spaceId={} datasetId={}", space.getId(), space.getDifyDatasetId());
        } catch (Exception e) {
            space.setSyncStatus("failed");
            space.setSyncError(StringUtils.substring(e.getMessage(), 0, 500));
            space.setSyncTime(new Date());
            log.error("Dify dataset sync failed spaceId={} err={}", space.getId(), e.getMessage());
        }
    }
}
