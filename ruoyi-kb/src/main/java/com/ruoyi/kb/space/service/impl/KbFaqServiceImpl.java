package com.ruoyi.kb.space.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.space.domain.KbFaq;
import com.ruoyi.kb.space.mapper.KbFaqMapper;
import com.ruoyi.kb.space.service.IKbFaqService;
@Service
public class KbFaqServiceImpl implements IKbFaqService {
    @Autowired private KbFaqMapper kbFaqMapper;
    public KbFaq selectKbFaqById(Long id) { return kbFaqMapper.selectKbFaqById(id); }
    public List<KbFaq> selectKbFaqList(KbFaq q) { return kbFaqMapper.selectKbFaqList(q); }
    public int insertKbFaq(KbFaq e) { return kbFaqMapper.insertKbFaq(e); }
    public int updateKbFaq(KbFaq e) { return kbFaqMapper.updateKbFaq(e); }
    public int deleteKbFaqByIds(Long[] ids) { return kbFaqMapper.deleteKbFaqByIds(ids); }
}
