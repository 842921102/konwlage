package com.ruoyi.kb.system.service;

import java.util.List;
import com.ruoyi.kb.system.domain.KbEnterprise;

public interface IKbEnterpriseService {
    KbEnterprise selectKbEnterpriseById(Long id);
    KbEnterprise selectKbEnterpriseFirst();
    List<KbEnterprise> selectKbEnterpriseList(KbEnterprise query);
    int insertKbEnterprise(KbEnterprise entity);
    int updateKbEnterprise(KbEnterprise entity);
    int deleteKbEnterpriseByIds(Long[] ids);
}
