package com.ruoyi.kb.model.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.model.domain.KbModelProvider;
import com.ruoyi.kb.model.mapper.KbModelProviderMapper;
import com.ruoyi.kb.model.service.IKbModelProviderService;
@Service
public class KbModelProviderServiceImpl implements IKbModelProviderService {
    @Autowired private KbModelProviderMapper kbModelProviderMapper;
    public KbModelProvider selectKbModelProviderById(Long id) { return kbModelProviderMapper.selectKbModelProviderById(id); }
    public List<KbModelProvider> selectKbModelProviderList(KbModelProvider q) { return kbModelProviderMapper.selectKbModelProviderList(q); }
    public int insertKbModelProvider(KbModelProvider e) { return kbModelProviderMapper.insertKbModelProvider(e); }
    public int updateKbModelProvider(KbModelProvider e) { return kbModelProviderMapper.updateKbModelProvider(e); }
    public int deleteKbModelProviderByIds(Long[] ids) { return kbModelProviderMapper.deleteKbModelProviderByIds(ids); }
}
