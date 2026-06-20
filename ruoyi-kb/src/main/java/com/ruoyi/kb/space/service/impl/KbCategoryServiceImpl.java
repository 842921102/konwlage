package com.ruoyi.kb.space.service.impl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.space.domain.KbCategory;
import com.ruoyi.kb.space.mapper.KbCategoryMapper;
import com.ruoyi.kb.space.service.IKbCategoryService;
@Service
public class KbCategoryServiceImpl implements IKbCategoryService {
    @Autowired private KbCategoryMapper kbCategoryMapper;
    public KbCategory selectKbCategoryById(Long id) { return kbCategoryMapper.selectKbCategoryById(id); }
    public List<KbCategory> selectKbCategoryList(KbCategory q) { return kbCategoryMapper.selectKbCategoryList(q); }
    public int insertKbCategory(KbCategory e) { return kbCategoryMapper.insertKbCategory(e); }
    public int updateKbCategory(KbCategory e) { return kbCategoryMapper.updateKbCategory(e); }
    public int deleteKbCategoryByIds(Long[] ids) { return kbCategoryMapper.deleteKbCategoryByIds(ids); }
}
