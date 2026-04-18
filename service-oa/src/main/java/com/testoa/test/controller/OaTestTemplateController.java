package com.testoa.test.controller;


import com.testoa.common.result.Result;
import com.testoa.model.process.TestTemplate;
import com.testoa.test.service.OaTestTemplateService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 审批模板 前端控制器
 * </p>
 *
 * @author atguigu
 * @since 2024-04-28
 */
@Api("审批管理")
@RestController
@RequestMapping("/admin/test/testTemplate")
@CrossOrigin
public class OaTestTemplateController {
    @Autowired
    private OaTestTemplateService oaprocessTemplateService;
    @ApiOperation("分页查询")
    @GetMapping("{page}/{limit}")
    public Result index(@PathVariable Long page,
                        @PathVariable Long limit){
        Page<TestTemplate> processTemplatePage = new Page<>(page, limit);
        IPage<TestTemplate> pageModel = oaprocessTemplateService.selectPage(processTemplatePage);
        return Result.ok(pageModel);
    }
    //@PreAuthorize("hasAuthority('bnt.processTemplate.list')")
    @ApiOperation(value = "获取")
    @GetMapping("get/{id}")
    public Result get(@PathVariable Long id) {
        TestTemplate testTemplate = oaprocessTemplateService.getById(id);
        return Result.ok(testTemplate);
    }

    //@PreAuthorize("hasAuthority('bnt.testTemplate.templateSet')")
    @ApiOperation(value = "新增")
    @PostMapping("save")
    public Result save(@RequestBody TestTemplate testTemplate) {
        oaprocessTemplateService.save(testTemplate);
        return Result.ok();
    }

    //@PreAuthorize("hasAuthority('bnt.testTemplate.templateSet')")
    @ApiOperation(value = "修改")
    @PutMapping("update")
    public Result updateById(@RequestBody TestTemplate testTemplate) {
        oaprocessTemplateService.updateById(testTemplate);
        return Result.ok();
    }

    //@PreAuthorize("hasAuthority('bnt.processTemplate.remove')")
    @ApiOperation(value = "删除")
    @DeleteMapping("remove/{id}")
    public Result remove(@PathVariable Long id) {
        oaprocessTemplateService.removeById(id);
        return Result.ok();
    }
    @ApiOperation(value = "上传流程定义")
    @PostMapping("/uploadProcessDefinition")
    public Result uploadProcessDefinition(MultipartFile file) throws FileNotFoundException {
        String path = new File(ResourceUtils.getURL("classpath:").getPath()).getAbsolutePath();

        String fileName = file.getOriginalFilename();
        // 上传目录
        File tempFile = new File(path + "/processes/");
        // 判断目录是否存着
        if (!tempFile.exists()) {
            tempFile.mkdirs();//创建目录
        }
        // 创建空文件用于写入文件
        File imageFile = new File(path + "/processes/" + fileName);
        //出现了问题先临时修复一下
//        File imageFile = new File("C:\\Users\\wangy\\OneDrive\\Desktop\\graduation\\Springboot3学习代码-尚硅谷\\guigu-oa-parent\\service-oa\\target\\classes\\processes");
        // 保存文件流到本地
        try {
            file.transferTo(imageFile);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail("上传失败");
        }

        Map<String, Object> map = new HashMap<>();
        //根据上传地址后续部署流程定义，文件名称为流程定义的默认key
        map.put("processDefinitionPath", "processes/" + fileName);
        map.put("processDefinitionKey", fileName.substring(0, fileName.lastIndexOf(".")));
        return Result.ok(map);
    }
    //部署流程定义（发布）
    @ApiOperation("发布")
    @GetMapping("publish/{id}")
    public Result publish(@PathVariable Long id){
        //修改模版发布状态1
        oaprocessTemplateService.publish(id);
        return Result.ok();
    }
}

