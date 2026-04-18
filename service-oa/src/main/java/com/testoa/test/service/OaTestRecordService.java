package com.testoa.test.service;

import com.testoa.model.process.TestRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 审批记录 服务类
 * </p>
 *
 * @author atguigu
 * @since 2024-05-01
 */
public interface OaTestRecordService extends IService<TestRecord> {
    void record(Long processId, Integer status, String description);

}
