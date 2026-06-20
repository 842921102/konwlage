package com.ruoyi.kb.system.mapper;

import java.util.List;
import com.ruoyi.kb.system.domain.KbEnterprise;

public interface KbEnterpriseMapper {
    KbEnterprise selectKbEnterpriseById(Long id);
    KbEnterprise selectKbEnterpriseFirst();
    List<KbEnterprise> selectKbEnterpriseList(KbEnterprise query);
    int insertKbEnterprise(KbEnterprise entity);
    int updateKbEnterprise(KbEnterprise entity);
    int deleteKbEnterpriseById(Long id);
    int deleteKbEnterpriseByIds(Long[] ids);
}
