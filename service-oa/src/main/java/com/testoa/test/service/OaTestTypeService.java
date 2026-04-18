package com.testoa.test.service;

import com.testoa.model.process.TestType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 审批类型 服务类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
public interface OaTestTypeService extends IService<TestType> {
    List<TestType> findProcessType();
}
