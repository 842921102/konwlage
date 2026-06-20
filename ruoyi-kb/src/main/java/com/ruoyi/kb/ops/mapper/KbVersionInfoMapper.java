package com.ruoyi.kb.ops.mapper;

import java.util.List;
import com.ruoyi.kb.ops.domain.KbVersionInfo;

public interface KbVersionInfoMapper {
    KbVersionInfo selectKbVersionInfoById(Long id);
    KbVersionInfo selectCurrentKbVersionInfo();
    List<KbVersionInfo> selectKbVersionInfoList(KbVersionInfo query);
    int insertKbVersionInfo(KbVersionInfo entity);
    int updateKbVersionInfo(KbVersionInfo entity);
}
