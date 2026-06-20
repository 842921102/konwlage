package com.ruoyi.kb.space.service;
import java.util.List;
import com.ruoyi.kb.space.domain.KbCategory;
public interface IKbCategoryService {
    KbCategory selectKbCategoryById(Long id);
    List<KbCategory> selectKbCategoryList(KbCategory query);
    int insertKbCategory(KbCategory entity);
    int updateKbCategory(KbCategory entity);
    int deleteKbCategoryByIds(Long[] ids);
}
