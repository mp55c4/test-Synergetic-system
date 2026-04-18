package com.testoa.test.service.impl;

import com.testoa.model.process.TestTemplate;
import com.testoa.model.process.TestType;
import com.testoa.test.mapper.OaTestTypeMapper;
import com.testoa.test.service.OaTestTemplateService;
import com.testoa.test.service.OaTestTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;

/**
 * <p>
 * 审批类型 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
@Service
public class OaTestTypeServiceImpl extends ServiceImpl<OaTestTypeMapper, TestType> implements OaTestTypeService {
    @Autowired
    private OaTestTemplateService oaTestTemplateService;
    @Override
    public List<TestType> findProcessType() {
        //1.查询所有审批分类，返回list集合
        List<TestType> testTypes = baseMapper.selectList(null);
        //2.遍历返回所有审批分类list集合
        for (TestType testType : testTypes) {
            //3.每个审批分类，查询对应审批模板，封装到每个审批分类里面
            Long typeId = testType.getId();
            LambdaQueryWrapper<TestTemplate> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TestTemplate::getProcessTypeId,typeId);
            List<TestTemplate> testTemplateList = oaTestTemplateService.list(wrapper);
            //应该使用迭代器来安全实现
            Iterator<TestTemplate> iterator = testTemplateList.iterator();
            while (iterator.hasNext()){
                TestTemplate testTemplate = iterator.next();
                if(testTemplate.getStatus() == 0){
                    iterator.remove();
                }
            }
            //stream流的写法
//            testTemplateList = testTemplateList.stream()
//                    .filter(processTemplate -> processTemplate.getStatus() == 1)
//                    .collect(Collectors.toList());
//如果用remove方式实现会出现currentmodificationexception
//            for(TestTemplate processTemplate : testTemplateList){
//                if(processTemplate.getStatus() == 0){
//                    testTemplateList.remove(processTemplate);
//                }
//            }
            //4.根据审批分类id查询对应审批模版数据list封装到每个审批分类对象里面
            testType.setTestTemplateList(testTemplateList);
        }
        return testTypes;
    }
}
