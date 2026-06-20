package com.ruoyi.kb.document.service;
import java.util.List;
import com.ruoyi.kb.document.domain.KbParseTask;
public interface IKbParseTaskService {
    KbParseTask selectKbParseTaskById(Long id);
    List<KbParseTask> selectKbParseTaskList(KbParseTask query);
    int insertKbParseTask(KbParseTask entity);
    int updateKbParseTask(KbParseTask entity);
    int deleteKbParseTaskByIds(Long[] ids);
}
