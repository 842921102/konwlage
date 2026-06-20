package com.ruoyi.kb.license.mapper;
import java.util.List;
import com.ruoyi.kb.license.domain.KbLicense;
public interface KbLicenseMapper {
    KbLicense selectKbLicenseById(Long id);
    List<KbLicense> selectKbLicenseList(KbLicense query);
    int insertKbLicense(KbLicense entity);
    int updateKbLicense(KbLicense entity);
    int deleteKbLicenseById(Long id);
    int deleteKbLicenseByIds(Long[] ids);
}
