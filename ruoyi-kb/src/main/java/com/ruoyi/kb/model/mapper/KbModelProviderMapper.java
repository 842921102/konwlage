package com.ruoyi.kb.model.mapper;
import java.util.List;
import com.ruoyi.kb.model.domain.KbModelProvider;
public interface KbModelProviderMapper {
    KbModelProvider selectKbModelProviderById(Long id);
    List<KbModelProvider> selectKbModelProviderList(KbModelProvider query);
    int insertKbModelProvider(KbModelProvider entity);
    int updateKbModelProvider(KbModelProvider entity);
    int deleteKbModelProviderById(Long id);
    int deleteKbModelProviderByIds(Long[] ids);
}
