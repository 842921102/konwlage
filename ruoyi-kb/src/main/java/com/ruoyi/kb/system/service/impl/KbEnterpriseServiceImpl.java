package com.ruoyi.kb.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.system.domain.KbEnterprise;
import com.ruoyi.kb.system.mapper.KbEnterpriseMapper;
import com.ruoyi.kb.system.service.IKbEnterpriseService;

@Service
public class KbEnterpriseServiceImpl implements IKbEnterpriseService {
    @Autowired
    private KbEnterpriseMapper mapper;

    @Override
    public KbEnterprise selectKbEnterpriseById(Long id) {
        return mapper.selectKbEnterpriseById(id);
    }

    @Override
    public KbEnterprise selectKbEnterpriseFirst() {
        return mapper.selectKbEnterpriseFirst();
    }

    @Override
    public List<KbEnterprise> selectKbEnterpriseList(KbEnterprise query) {
        return mapper.selectKbEnterpriseList(query);
    }

    @Override
    public int insertKbEnterprise(KbEnterprise entity) {
        return mapper.insertKbEnterprise(entity);
    }

    @Override
    public int updateKbEnterprise(KbEnterprise entity) {
        return mapper.updateKbEnterprise(entity);
    }

    @Override
    public int deleteKbEnterpriseByIds(Long[] ids) {
        return mapper.deleteKbEnterpriseByIds(ids);
    }
}
