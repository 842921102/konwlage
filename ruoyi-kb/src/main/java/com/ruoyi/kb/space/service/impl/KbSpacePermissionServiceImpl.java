package com.ruoyi.kb.space.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.space.domain.KbSpacePermission;
import com.ruoyi.kb.space.mapper.KbSpacePermissionMapper;
import com.ruoyi.kb.space.service.IKbSpacePermissionService;
@Service
public class KbSpacePermissionServiceImpl implements IKbSpacePermissionService {
    @Autowired private KbSpacePermissionMapper kbSpacePermissionMapper;
    public KbSpacePermission selectKbSpacePermissionById(Long id) { return kbSpacePermissionMapper.selectKbSpacePermissionById(id); }
    public List<KbSpacePermission> selectKbSpacePermissionList(KbSpacePermission q) { return kbSpacePermissionMapper.selectKbSpacePermissionList(q); }
    public int insertKbSpacePermission(KbSpacePermission e) { return kbSpacePermissionMapper.insertKbSpacePermission(e); }
    public int updateKbSpacePermission(KbSpacePermission e) { return kbSpacePermissionMapper.updateKbSpacePermission(e); }
    public int deleteKbSpacePermissionByIds(Long[] ids) { return kbSpacePermissionMapper.deleteKbSpacePermissionByIds(ids); }
}
