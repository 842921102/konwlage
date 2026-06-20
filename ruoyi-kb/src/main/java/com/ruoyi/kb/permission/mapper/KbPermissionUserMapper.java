package com.ruoyi.kb.permission.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** Resolve user dept/role from RuoYi sys_* tables */
public interface KbPermissionUserMapper {
    Long selectDeptIdByUserId(@Param("userId") Long userId);

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    String selectNickNameByUserId(@Param("userId") Long userId);
}
