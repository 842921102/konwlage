package com.ruoyi.kb.space.service;
import java.util.List;
import java.util.Map;
import com.ruoyi.kb.space.domain.KbSpace;
public interface IKbSpaceService {
    KbSpace selectKbSpaceById(Long id);
    List<KbSpace> selectKbSpaceList(KbSpace query);
    List<KbSpace> selectKbSpaceListForUser(Long userId, KbSpace query);
    List<KbSpace> selectKbSpaceListForUpload(Long userId, KbSpace query);
    int insertKbSpace(KbSpace entity);
    int insertKbSpaceWithDify(KbSpace entity, boolean syncDify);
    int updateKbSpace(KbSpace entity);
    int deleteKbSpaceByIds(Long[] ids);
    Map<String, Object> syncToDify(Long spaceId, String username);
    List<KbSpace> listAccessibleSpaces(Long userId);
    List<KbSpace> listAskableSpaces(Long userId);
    List<Map<String, Object>> listAccessibleSpacesWithMeta(Long userId);
    List<Map<String, Object>> listAskableSpacesWithMeta(Long userId);
    Map<String, Object> getSpacePermissionsForUser(Long userId, Long spaceId);
}
