package com.ruoyi.kb.document.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.document.domain.KbParseTask;
import com.ruoyi.kb.document.mapper.KbParseTaskMapper;
import com.ruoyi.kb.document.service.IKbParseTaskService;
@Service
public class KbParseTaskServiceImpl implements IKbParseTaskService {
    @Autowired private KbParseTaskMapper kbParseTaskMapper;
    public KbParseTask selectKbParseTaskById(Long id) { return kbParseTaskMapper.selectKbParseTaskById(id); }
    public List<KbParseTask> selectKbParseTaskList(KbParseTask q) { return kbParseTaskMapper.selectKbParseTaskList(q); }
    public int insertKbParseTask(KbParseTask e) { return kbParseTaskMapper.insertKbParseTask(e); }
    public int updateKbParseTask(KbParseTask e) { return kbParseTaskMapper.updateKbParseTask(e); }
    public int deleteKbParseTaskByIds(Long[] ids) { return kbParseTaskMapper.deleteKbParseTaskByIds(ids); }
}
