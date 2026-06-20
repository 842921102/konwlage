package com.ruoyi.kb.model.mapper;
import java.util.List;
import com.ruoyi.kb.model.domain.KbModelConfig;
public interface KbModelConfigMapper {
    KbModelConfig selectKbModelConfigById(Long id);
    List<KbModelConfig> selectKbModelConfigList(KbModelConfig query);
    int insertKbModelConfig(KbModelConfig entity);
    int updateKbModelConfig(KbModelConfig entity);
    int deleteKbModelConfigById(Long id);
    int deleteKbModelConfigByIds(Long[] ids);
}
