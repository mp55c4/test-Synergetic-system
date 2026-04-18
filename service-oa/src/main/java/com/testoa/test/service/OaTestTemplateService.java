package com.testoa.test.service;

import com.testoa.model.process.TestTemplate;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 审批模板 服务类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
public interface OaTestTemplateService extends IService<TestTemplate> {

    IPage<TestTemplate> selectPage(Page<TestTemplate> processTemplatePage);

    void publish(Long id);

}
