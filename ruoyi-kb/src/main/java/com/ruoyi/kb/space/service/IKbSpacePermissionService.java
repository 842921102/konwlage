package com.ruoyi.kb.space.service;
import java.util.List;
import com.ruoyi.kb.space.domain.KbSpacePermission;
public interface IKbSpacePermissionService {
    KbSpacePermission selectKbSpacePermissionById(Long id);
    List<KbSpacePermission> selectKbSpacePermissionList(KbSpacePermission query);
    int insertKbSpacePermission(KbSpacePermission entity);
    int updateKbSpacePermission(KbSpacePermission entity);
    int deleteKbSpacePermissionByIds(Long[] ids);
}
