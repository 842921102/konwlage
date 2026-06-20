package com.ruoyi.kb.license.service;
import java.util.List;
import com.ruoyi.kb.license.domain.KbLicense;
public interface IKbLicenseService {
    KbLicense selectKbLicenseById(Long id);
    List<KbLicense> selectKbLicenseList(KbLicense query);
    int insertKbLicense(KbLicense entity);
    int updateKbLicense(KbLicense entity);
    int deleteKbLicenseByIds(Long[] ids);
}
