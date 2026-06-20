package com.ruoyi.kb.license.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.license.domain.KbLicense;
import com.ruoyi.kb.license.mapper.KbLicenseMapper;
import com.ruoyi.kb.license.service.IKbLicenseService;
@Service
public class KbLicenseServiceImpl implements IKbLicenseService {
    @Autowired private KbLicenseMapper kbLicenseMapper;
    public KbLicense selectKbLicenseById(Long id) { return kbLicenseMapper.selectKbLicenseById(id); }
    public List<KbLicense> selectKbLicenseList(KbLicense q) { return kbLicenseMapper.selectKbLicenseList(q); }
    public int insertKbLicense(KbLicense e) { return kbLicenseMapper.insertKbLicense(e); }
    public int updateKbLicense(KbLicense e) { return kbLicenseMapper.updateKbLicense(e); }
    public int deleteKbLicenseByIds(Long[] ids) { return kbLicenseMapper.deleteKbLicenseByIds(ids); }
}
