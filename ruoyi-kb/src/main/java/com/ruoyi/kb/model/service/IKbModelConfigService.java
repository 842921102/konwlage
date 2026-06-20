package com.ruoyi.kb.model.service;
import java.util.List;
import com.ruoyi.kb.model.domain.KbModelConfig;
public interface IKbModelConfigService {
    KbModelConfig selectKbModelConfigById(Long id);
    List<KbModelConfig> selectKbModelConfigList(KbModelConfig query);
    int insertKbModelConfig(KbModelConfig entity);
    int updateKbModelConfig(KbModelConfig entity);
    int deleteKbModelConfigByIds(Long[] ids);
}
