package com.testoa.auth.service;

import com.testoa.model.system.SysRole;
import com.testoa.vo.system.AssginRoleVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface SysRoleService extends IService<SysRole> {

    void doAssign(AssginRoleVo assginRoleVo);

    Map<String, Object> findRoleDataByUserId(Long userId);
}
