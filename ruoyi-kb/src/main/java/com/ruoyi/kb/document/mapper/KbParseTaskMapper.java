package com.ruoyi.kb.document.mapper;
import java.util.List;
import com.ruoyi.kb.document.domain.KbParseTask;
public interface KbParseTaskMapper {
    KbParseTask selectKbParseTaskById(Long id);
    List<KbParseTask> selectKbParseTaskList(KbParseTask query);
    int insertKbParseTask(KbParseTask entity);
    int updateKbParseTask(KbParseTask entity);
    int deleteKbParseTaskById(Long id);
    int deleteKbParseTaskByIds(Long[] ids);
}
