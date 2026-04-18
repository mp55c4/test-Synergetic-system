package com.testoa.test.controller;


import com.testoa.common.result.Result;
import com.testoa.model.process.TestType;
import com.testoa.test.service.OaTestTypeService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 审批类型 前端控制器
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
@Api(value = "审批类型", tags = "审批类型")

@RestController
@RequestMapping("/admin/test/testType")
public class TestTypeController {
    @Autowired
    private OaTestTypeService oaTestTypeService;
    @ApiOperation(value = "获取全部审批分类")
    @GetMapping("findAll")
    public Result findAll() {
        return Result.ok(oaTestTypeService.list());
    }

    @ApiOperation("获取分页列表")
    @GetMapping("{page}/{limit}")
    public Result index(@PathVariable Long page,
                        @PathVariable Long limit){
        Page<TestType> pageParam = new Page<>(page, limit);
        IPage<TestType> pageModel = oaTestTypeService.page(pageParam);
        return Result.ok(pageModel);
    }
    @ApiOperation("获取")
    @GetMapping("get/{id}")
    public Result get(@PathVariable Long id){
        TestType byId = oaTestTypeService.getById(id);
        return Result.ok(byId);
    }
    @ApiOperation("新增")
    @PostMapping("save")
    public Result save(@RequestBody TestType testType){
        oaTestTypeService.save(testType);
        return Result.ok(null);
    }
    @ApiOperation("修改")
    @PutMapping("update")
    public Result updateById(@RequestBody TestType testType){
        oaTestTypeService.updateById(testType);
        return Result.ok(null);
    }
    @ApiOperation("删除")
    @DeleteMapping("remove/{id}")
    public Result remove(@PathVariable Long id){
        oaTestTypeService.removeById(id);
        return Result.ok(null);
    }

}

