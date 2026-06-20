package com.ruoyi.kb.auth.mapper;

import java.util.List;
import com.ruoyi.kb.auth.domain.KbLoginConfig;

public interface KbLoginConfigMapper {
    KbLoginConfig selectById(Long id);

    KbLoginConfig selectByProvider(String provider);

    List<KbLoginConfig> selectList(KbLoginConfig query);

    int insert(KbLoginConfig entity);

    int update(KbLoginConfig entity);
}
