package com.ruoyi.kb.model.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.model.domain.KbModelConfig;
import com.ruoyi.kb.model.mapper.KbModelConfigMapper;
import com.ruoyi.kb.model.service.IKbModelConfigService;
@Service
public class KbModelConfigServiceImpl implements IKbModelConfigService {
    @Autowired private KbModelConfigMapper kbModelConfigMapper;
    public KbModelConfig selectKbModelConfigById(Long id) { return kbModelConfigMapper.selectKbModelConfigById(id); }
    public List<KbModelConfig> selectKbModelConfigList(KbModelConfig q) { return kbModelConfigMapper.selectKbModelConfigList(q); }
    public int insertKbModelConfig(KbModelConfig e) { return kbModelConfigMapper.insertKbModelConfig(e); }
    public int updateKbModelConfig(KbModelConfig e) { return kbModelConfigMapper.updateKbModelConfig(e); }
    public int deleteKbModelConfigByIds(Long[] ids) { return kbModelConfigMapper.deleteKbModelConfigByIds(ids); }
}
