package com.ruoyi.kb.space.mapper;
import java.util.List;
import com.ruoyi.kb.space.domain.KbFaq;
public interface KbFaqMapper {
    KbFaq selectKbFaqById(Long id);
    List<KbFaq> selectKbFaqList(KbFaq query);
    int insertKbFaq(KbFaq entity);
    int updateKbFaq(KbFaq entity);
    int deleteKbFaqById(Long id);
    int deleteKbFaqByIds(Long[] ids);
}
