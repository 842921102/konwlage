package com.ruoyi.kb.space.mapper;
import java.util.List;
import com.ruoyi.kb.space.domain.KbSpace;
public interface KbSpaceMapper {
    KbSpace selectKbSpaceById(Long id);
    List<KbSpace> selectKbSpaceList(KbSpace query);
    int insertKbSpace(KbSpace entity);
    int updateKbSpace(KbSpace entity);
    int deleteKbSpaceById(Long id);
    int deleteKbSpaceByIds(Long[] ids);
}
