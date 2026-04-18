package com.testoa.test.service.impl;

import com.testoa.model.process.TestTemplate;
import com.testoa.model.process.TestType;
import com.testoa.test.mapper.OaTestTemplateMapper;
import com.testoa.test.service.OaTestService;
import com.testoa.test.service.OaTestTemplateService;
import com.testoa.test.service.OaTestTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * <p>
 * 审批模板 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
@Service
public class OaTestTemplateServiceImpl extends ServiceImpl<OaTestTemplateMapper, TestTemplate> implements OaTestTemplateService {
    @Autowired
    private OaTestTypeService processTypeService;
    @Autowired
    private OaTestService processService;

    @Override
    public IPage<TestTemplate> selectPage(Page<TestTemplate> processTemplatePage) {
        //1.调用mapper方法实现分页查询
        Page<TestTemplate> page = baseMapper.selectPage(processTemplatePage, null);
        //2.分页查询之后返回分页数据，从分页数据获取列表list集合
        List<TestTemplate> testTemplatePageRecords = processTemplatePage.getRecords();
        //3.遍历list集合，得到每个对象的审批类型id
        for(TestTemplate testTemplate : testTemplatePageRecords){
            //得到每个对象的审批类型ID
            Long processTypeId = testTemplate.getProcessTypeId();
            //4根据审批类型id，查询审批类型名称
            LambdaQueryWrapper<TestType> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TestType::getId,processTypeId);
            TestType testType = processTypeService.getOne(wrapper);
            if(testType == null){
                continue;
            }
            //完成最终封装processTypeName
            testTemplate.setProcessTypeName(testType.getName());

        }
        return page;
    }

    @Override
    public void publish(Long id) {
        TestTemplate testTemplate = baseMapper.selectById(id);
        testTemplate.setStatus(1);
        baseMapper.updateById(testTemplate);
        //优化
        if(!StringUtils.isEmpty(testTemplate.getProcessDefinitionPath())) {
            processService.deployByZip(testTemplate.getProcessDefinitionPath());
        }
    }
}
