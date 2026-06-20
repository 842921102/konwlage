package com.ruoyi.kb.document.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.document.domain.KbDocumentTag;
import com.ruoyi.kb.document.mapper.KbDocumentTagMapper;
import com.ruoyi.kb.document.service.IKbDocumentTagService;
@Service
public class KbDocumentTagServiceImpl implements IKbDocumentTagService {
    @Autowired private KbDocumentTagMapper kbDocumentTagMapper;
    public KbDocumentTag selectKbDocumentTagById(Long id) { return kbDocumentTagMapper.selectKbDocumentTagById(id); }
    public List<KbDocumentTag> selectKbDocumentTagList(KbDocumentTag q) { return kbDocumentTagMapper.selectKbDocumentTagList(q); }
    public int insertKbDocumentTag(KbDocumentTag e) { return kbDocumentTagMapper.insertKbDocumentTag(e); }
    public int updateKbDocumentTag(KbDocumentTag e) { return kbDocumentTagMapper.updateKbDocumentTag(e); }
    public int deleteKbDocumentTagByIds(Long[] ids) { return kbDocumentTagMapper.deleteKbDocumentTagByIds(ids); }
}
