package com.ruoyi.kb.ops.mapper;

import java.util.List;
import com.ruoyi.kb.ops.domain.KbSchemaVersion;

public interface KbSchemaVersionMapper {
    KbSchemaVersion selectByScriptName(String scriptName);
    List<KbSchemaVersion> selectKbSchemaVersionList(KbSchemaVersion query);
    int insertKbSchemaVersion(KbSchemaVersion entity);
}
