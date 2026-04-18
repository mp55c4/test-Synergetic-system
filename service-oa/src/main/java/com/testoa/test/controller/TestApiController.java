package com.testoa.test.controller;

import com.testoa.common.result.Result;
import com.testoa.model.process.TestTemplate;
import com.testoa.test.service.OaTestService;
import com.testoa.test.service.OaTestTemplateService;
import com.testoa.test.service.OaTestTypeService;
import com.testoa.vo.test.TestFormVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api("审批流管理")
@RestController
@RequestMapping("/admin/test")
@CrossOrigin  //跨域

public class TestApiController {
    @Autowired
    private OaTestTypeService processTypeService;
    @Autowired
    private OaTestTemplateService processTemplateService;
    @Autowired
    private OaTestService processService;
    @ApiOperation(value = "启动流程")
    @PostMapping("/startUp")
    public Result start(@RequestBody TestFormVo testFormVo) {
        processService.startUp(testFormVo);
        return Result.ok();
    }
    @ApiOperation("获取全部审批分类及模板")
    @GetMapping("findProcessType")
    public Result findProcessType(){

        return Result.ok(processTypeService.findProcessType());
    }
    @ApiOperation("获取审批模板")
    @GetMapping("getProcessTemplate/{processTemplateId}")
    public Result get(@PathVariable Long processTemplateId){
        TestTemplate testTemplate = processTemplateService.getById(processTemplateId);
        return Result.ok(testTemplate);
    }
    @ApiOperation(value = "获取审批详情")
    @GetMapping("show/{id}")
    public Result show(@PathVariable Long id) {
        return Result.ok(processService.show(id));
    }
}
