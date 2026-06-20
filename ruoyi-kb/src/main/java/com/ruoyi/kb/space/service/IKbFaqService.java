package com.ruoyi.kb.space.service;
import java.util.List;
import com.ruoyi.kb.space.domain.KbFaq;
public interface IKbFaqService {
    KbFaq selectKbFaqById(Long id);
    List<KbFaq> selectKbFaqList(KbFaq query);
    int insertKbFaq(KbFaq entity);
    int updateKbFaq(KbFaq entity);
    int deleteKbFaqByIds(Long[] ids);
}
