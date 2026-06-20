package com.ruoyi.kb.model.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.model.domain.KbDifyConfig;
import com.ruoyi.kb.model.mapper.KbDifyConfigMapper;
import com.ruoyi.kb.model.service.IKbDifyConfigService;
@Service
public class KbDifyConfigServiceImpl implements IKbDifyConfigService {
    @Autowired private KbDifyConfigMapper kbDifyConfigMapper;
    public KbDifyConfig selectKbDifyConfigById(Long id) { return kbDifyConfigMapper.selectKbDifyConfigById(id); }
    public List<KbDifyConfig> selectKbDifyConfigList(KbDifyConfig q) { return kbDifyConfigMapper.selectKbDifyConfigList(q); }
    public int insertKbDifyConfig(KbDifyConfig e) { return kbDifyConfigMapper.insertKbDifyConfig(e); }
    public int updateKbDifyConfig(KbDifyConfig e) { return kbDifyConfigMapper.updateKbDifyConfig(e); }
    public int deleteKbDifyConfigByIds(Long[] ids) { return kbDifyConfigMapper.deleteKbDifyConfigByIds(ids); }
}
