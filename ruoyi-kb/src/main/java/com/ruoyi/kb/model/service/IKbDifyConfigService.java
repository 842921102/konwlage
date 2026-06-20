package com.ruoyi.kb.model.service;
import java.util.List;
import com.ruoyi.kb.model.domain.KbDifyConfig;
public interface IKbDifyConfigService {
    KbDifyConfig selectKbDifyConfigById(Long id);
    List<KbDifyConfig> selectKbDifyConfigList(KbDifyConfig query);
    int insertKbDifyConfig(KbDifyConfig entity);
    int updateKbDifyConfig(KbDifyConfig entity);
    int deleteKbDifyConfigByIds(Long[] ids);
}
