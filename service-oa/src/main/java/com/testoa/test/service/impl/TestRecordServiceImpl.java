package com.testoa.test.service.impl;

import com.testoa.auth.service.SysUserService;
import com.testoa.model.process.TestRecord;
import com.testoa.model.system.SysUser;
import com.testoa.test.mapper.OaTestRecordMapper;
import com.testoa.test.service.OaTestRecordService;
import com.testoa.security.custom.LoginUserInfoHelper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 审批记录 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2024-05-01
 */
@Service
public class TestRecordServiceImpl extends ServiceImpl<OaTestRecordMapper, TestRecord> implements OaTestRecordService {

    @Autowired
    private OaTestRecordService processRecordService;
    @Autowired
    private OaTestRecordMapper processRecordMapper;

    @Autowired
    private SysUserService sysUserService;

    @Override
    public void record(Long processId, Integer status, String description) {
        SysUser sysUser = sysUserService.getById(LoginUserInfoHelper.getUserId());
        TestRecord testRecord = new TestRecord();
        testRecord.setProcessId(processId);
        testRecord.setStatus(status);
        testRecord.setDescription(description);
        testRecord.setOperateUserId(sysUser.getId());
        testRecord.setOperateUser(sysUser.getName());
        processRecordMapper.insert(testRecord);
    }

}
