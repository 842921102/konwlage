package com.ruoyi.kb.space.mapper;
import java.util.List;
import com.ruoyi.kb.space.domain.KbSpacePermission;
public interface KbSpacePermissionMapper {
    KbSpacePermission selectKbSpacePermissionById(Long id);
    List<KbSpacePermission> selectKbSpacePermissionList(KbSpacePermission query);
    int insertKbSpacePermission(KbSpacePermission entity);
    int updateKbSpacePermission(KbSpacePermission entity);
    int deleteKbSpacePermissionById(Long id);
    int deleteKbSpacePermissionByIds(Long[] ids);
}
