package com.ruoyi.kb.space.mapper;
import java.util.List;
import com.ruoyi.kb.space.domain.KbCategory;
public interface KbCategoryMapper {
    KbCategory selectKbCategoryById(Long id);
    List<KbCategory> selectKbCategoryList(KbCategory query);
    int insertKbCategory(KbCategory entity);
    int updateKbCategory(KbCategory entity);
    int deleteKbCategoryById(Long id);
    int deleteKbCategoryByIds(Long[] ids);
}
