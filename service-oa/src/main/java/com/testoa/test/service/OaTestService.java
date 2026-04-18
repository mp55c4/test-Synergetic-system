package com.testoa.test.service;

import com.testoa.model.process.Test;
import com.testoa.vo.test.ApprovalVo;
import com.testoa.vo.test.TestFormVo;
import com.testoa.vo.test.TestQueryVo;
import com.testoa.vo.test.TestVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * <p>
 * 审批类型 服务类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-29
 */

public interface OaTestService extends IService<Test> {
    IPage<TestVo> selectPage1(Page<TestVo> pageParam);
    IPage<TestVo> selectPage(Page<TestVo> pageParam, TestQueryVo testQueryVo);
    void deployByZip(String deployPath);

    void startUp(TestFormVo testFormVo);

    Object findPending(Page<Test> pageParam);
    Map<String, Object> show(Long id);
    void approve(ApprovalVo approvalVo);
    IPage<TestVo> findProcessed(Page<Test> pageParam);
    IPage<TestVo> findStarted(Page<TestVo> pageParam);
}
