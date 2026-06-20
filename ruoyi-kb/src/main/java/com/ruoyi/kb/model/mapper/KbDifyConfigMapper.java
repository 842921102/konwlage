package com.ruoyi.kb.model.mapper;
import java.util.List;
import com.ruoyi.kb.model.domain.KbDifyConfig;
public interface KbDifyConfigMapper {
    KbDifyConfig selectKbDifyConfigById(Long id);
    List<KbDifyConfig> selectKbDifyConfigList(KbDifyConfig query);
    int insertKbDifyConfig(KbDifyConfig entity);
    int updateKbDifyConfig(KbDifyConfig entity);
    int deleteKbDifyConfigById(Long id);
    int deleteKbDifyConfigByIds(Long[] ids);
}
