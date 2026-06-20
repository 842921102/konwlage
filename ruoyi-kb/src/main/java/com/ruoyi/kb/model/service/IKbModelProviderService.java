package com.ruoyi.kb.model.service;
import java.util.List;
import com.ruoyi.kb.model.domain.KbModelProvider;
public interface IKbModelProviderService {
    KbModelProvider selectKbModelProviderById(Long id);
    List<KbModelProvider> selectKbModelProviderList(KbModelProvider query);
    int insertKbModelProvider(KbModelProvider entity);
    int updateKbModelProvider(KbModelProvider entity);
    int deleteKbModelProviderByIds(Long[] ids);
}
