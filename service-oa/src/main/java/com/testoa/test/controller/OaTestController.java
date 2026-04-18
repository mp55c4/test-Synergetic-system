package com.testoa.test.controller;


import com.testoa.common.result.Result;
import com.testoa.model.process.Test;
import com.testoa.test.service.OaTestService;
import com.testoa.vo.test.ApprovalVo;
import com.testoa.vo.test.TestQueryVo;
import com.testoa.vo.test.TestVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 审批类型 前端控制器
 * </p>
 *
 * @author atguigu
 * @since 2024-04-29
 */
@Api("审批流管理")
@RestController
@RequestMapping("/admin/test")
@CrossOrigin
public class OaTestController {
    @Autowired
    private OaTestService processService;
    @ApiOperation("获取分页列表")
    @GetMapping("{page}/{limit}")
    public Result index(@PathVariable Long page,
                        @PathVariable Long limit, TestQueryVo testQueryVo) {
        Page<TestVo> pageParam = new Page<>(page, limit);

//        IPage<TestVo> processVoIPage = processService.selectPage1(pageParam);
        IPage<TestVo> pageModel1 = processService.selectPage(pageParam, testQueryVo);
        return Result.ok(pageModel1);
    }
    @ApiOperation(value = "待处理")
    @GetMapping("/findPending/{page}/{limit}")
    public Result findPending(
            @ApiParam(name = "page", value = "当前页码", required = true)
            @PathVariable Long page,

            @ApiParam(name = "limit", value = "每页记录数", required = true)
            @PathVariable Long limit) {
        Page<Test> pageParam = new Page<>(page, limit);
        return Result.ok(processService.findPending(pageParam));
    }
    @ApiOperation(value = "审批")
    @PostMapping("approve")
    public Result approve(@RequestBody ApprovalVo approvalVo) {
        processService.approve(approvalVo);
        return Result.ok();
    }
    @ApiOperation(value = "已处理")
    @GetMapping("/findProcessed/{page}/{limit}")
    public Result findProcessed(
            @ApiParam(name = "page", value = "当前页码", required = true)
            @PathVariable Long page,
            @ApiParam(name = "limit", value = "每页记录数", required = true)
            @PathVariable Long limit) {
        Page<Test> pageParam = new Page<>(page, limit);
        return Result.ok(processService.findProcessed(pageParam));
    }
    @ApiOperation(value = "已发起")
    @GetMapping("/findStarted/{page}/{limit}")
    public Result findStarted(
            @ApiParam(name = "page", value = "当前页码", required = true)
            @PathVariable Long page,

            @ApiParam(name = "limit", value = "每页记录数", required = true)
            @PathVariable Long limit) {
        Page<TestVo> pageParam = new Page<>(page, limit);
        return Result.ok(processService.findStarted(pageParam));
    }
}

