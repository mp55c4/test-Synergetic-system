package com.testoa.test.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.testoa.auth.service.SysUserService;
import com.testoa.model.process.Test;
import com.testoa.model.process.TestRecord;
import com.testoa.model.process.TestTemplate;
import com.testoa.model.system.SysUser;
import com.testoa.test.mapper.OaTestMapper;
import com.testoa.test.service.OaTestRecordService;
import com.testoa.test.service.OaTestService;
import com.testoa.test.service.OaTestTemplateService;
import com.testoa.security.custom.LoginUserInfoHelper;
import com.testoa.vo.test.ApprovalVo;
import com.testoa.vo.test.TestFormVo;
import com.testoa.vo.test.TestQueryVo;
import com.testoa.vo.test.TestVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.bpmn.model.EndEvent;
import org.activiti.bpmn.model.FlowNode;
import org.activiti.bpmn.model.SequenceFlow;
import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricTaskInstanceQuery;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.Deployment;
import org.activiti.engine.task.TaskQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipInputStream;

/**
 * <p>
 * 审批类型 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2024-04-29
 */
@Service
public class OaTestServiceImpl extends ServiceImpl<OaTestMapper, Test> implements OaTestService {

    @Autowired
    private OaTestTemplateService processTemplateService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;
    @Autowired
    private RepositoryService repositoryService;
    @Autowired
    private OaTestRecordService processRecordService;
    @Autowired
    private HistoryService historyService;

    @Override
    public IPage<TestVo> selectPage1(Page<TestVo> pageParam) {
        IPage<TestVo> pageModel = baseMapper.selectPage1(pageParam);
        return pageModel;
    }

    //审批管理列表
    @Override
    public IPage<TestVo> selectPage(Page<TestVo> pageParam, TestQueryVo testQueryVo) {
        IPage<TestVo> pageModel = baseMapper.selectPage(pageParam, testQueryVo);
        return pageModel;
    }

    @Override
    public void deployByZip(String deployPath) {
        //定义zip输入流
        InputStream inputStream = this
                .getClass()
                .getClassLoader()
                .getResourceAsStream(deployPath);

        ZipInputStream zipInputStream = new ZipInputStream(inputStream);
        //流程部署
        Deployment deploy = repositoryService.createDeployment()
                .addZipInputStream(zipInputStream)
                .deploy();
    }

    @Override
    public void startUp(TestFormVo testFormVo) {
        //1.根据用户id获取用户信息
        SysUser sysUser = sysUserService.getById(LoginUserInfoHelper.getUserId());
        //2.根据审批模板id获取模板信息
        TestTemplate testTemplate = processTemplateService.getById(testFormVo.getProcessTemplateId());
        //3保存提交审批信息到业务表oa_process
        Test test = new Test();
        //原来的代码中没有processid你获取个毛逻辑写的混乱，无语
        //查询process表中的最后一个值，让id值加一，赋给process.getID(),
        List<Test> processesList = baseMapper.selectList(null);
        Test test1 = processesList.get(processesList.size()-1);
        //processFormVo复制到process对象里面
        BeanUtils.copyProperties(testFormVo, test);// 启动流程实例-RuntimeService
        //4.1流程定义key
        String processDefinitionKey = testTemplate.getProcessDefinitionKey();
        //4.2业务key processId
        String businessKey = String.valueOf(test1.getId()+1);
        //4.3流程参数
        Map<String, Object> variables = new HashMap<>();
        //4.4将表单数据放入流程实例中
        JSONObject jsonObject = JSON.parseObject(test.getFormValues());
        JSONObject formData = jsonObject.getJSONObject("formData");
        Map<String, Object> map = new HashMap<>();
        //循环转换
        for (Map.Entry<String, Object> entry : formData.entrySet()) {
            map.put(entry.getKey(), entry.getValue());
        }
        variables.put("data", map);
        //启动流程实例
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(processDefinitionKey,
                businessKey, variables);
        //其他值
        String workNo = System.currentTimeMillis() + "";
        test.setProcessCode(workNo);
        test.setUserId(LoginUserInfoHelper.getUserId());
        test.setFormValues(testFormVo.getFormValues());
        test.setTitle(sysUser.getName() + "发起" + testTemplate.getName() + "提测申请");
        test.setStatus(1);
        test.setProcessInstanceId(processInstance.getProcessInstanceId());
        baseMapper.insert(test);
        //业务表关联当前流程实例id
        String processInstanceId = test.getProcessInstanceId();
        test.setProcessInstanceId(processInstanceId);
        //5计算下一个审批人，可能有多个（并行审批）
        List<Task> taskList = this.getCurrentTaskList(processInstanceId);
        if (!CollectionUtils.isEmpty(taskList)) {
            List<String> assigneeList = new ArrayList<>();
            for(Task task : taskList) {
                SysUser user = sysUserService.getUserByUserName(task.getAssignee());
                assigneeList.add(user.getName());

                //推送消息给下一个审批人，后续完善
            }
            test.setDescription("等待" + StringUtils.join(assigneeList.toArray(), ",") + "审批");
        }

        baseMapper.updateById(test);
        //记录操作行为
        processRecordService.record(test.getId(), 1, "发起申请");
    }

    @Override
    public Object findPending(Page<Test> pageParam) {
        // 根据当前人的ID查询
        TaskQuery query = taskService.createTaskQuery().taskAssignee(LoginUserInfoHelper.getUsername()).orderByTaskCreateTime().desc();
        String username = LoginUserInfoHelper.getUsername();
        //调用方法分页条件查询，返回list集合，代办任务集合
        //listPage有两个参数
        //第一个参数：开始位置  第二个参数：每页显示记录数
        List<Task> list = query.listPage((int) ((pageParam.getCurrent() - 1) * pageParam.getSize()), (int) pageParam.getSize());
        long totalCount = query.count();

        List<TestVo> processList = new ArrayList<>();
        // 根据流程的业务ID查询实体并关联
        for (Task item : list) {
            String processInstanceId = item.getProcessInstanceId();
            ProcessInstance processInstance = runtimeService
                    .createProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .singleResult();
            if (processInstance == null) {
                continue;
            }
            // 业务key
            String businessKey = processInstance.getBusinessKey();
            if (businessKey == null) {
                continue;
            }
            // 业务id
            Test test = this.getById(Long.parseLong(businessKey));
            TestVo testVo = new TestVo();
            BeanUtils.copyProperties(test, testVo);
            testVo.setTaskId(item.getId());
            processList.add(testVo);
        }
        IPage<TestVo> page = new Page<TestVo>(pageParam.getCurrent(), pageParam.getSize(), totalCount);
        page.setRecords(processList);
        return page;
    }

    @Override
    public Map<String, Object> show(Long id) {
        Test test = this.getById(id);
        List<TestRecord> testRecordList = processRecordService.list(new LambdaQueryWrapper<TestRecord>().eq(TestRecord::getProcessId, id));
        TestTemplate testTemplate = processTemplateService.getById(test.getProcessTemplateId());
        Map<String, Object> map = new HashMap<>();
        map.put("process", test);
        map.put("processRecordList", testRecordList);
        map.put("processTemplate", testTemplate);
        //计算当前用户是否可以审批，能够查看详情的用户不是都能审批，审批后也不能重复审批
        boolean isApprove = false;
        List<Task> taskList = this.getCurrentTaskList(test.getProcessInstanceId());
        if (!CollectionUtils.isEmpty(taskList)) {
            for(Task task : taskList) {
                if(task.getAssignee().equals(LoginUserInfoHelper.getUsername())) {
                    isApprove = true;
                }
            }
        }
        map.put("isApprove", isApprove);
        return map;
    }

    @Override
    public void approve(ApprovalVo approvalVo) {
        //获取流程变量
        Map<String, Object> variables1 = taskService.getVariables(approvalVo.getTaskId());
        for (Map.Entry<String, Object> entry : variables1.entrySet()) {
            System.out.println("Key = " + entry.getKey() + ", Value = " + entry.getValue());
        }
        String taskId = approvalVo.getTaskId();
        //判断状态
        if (approvalVo.getStatus() == 1) {
            //已通过
            Map<String, Object> variables = new HashMap<String, Object>();
            taskService.complete(taskId, variables);
        } else {
            //驳回
            this.endTask(taskId);
        }
        //记录审批记录
        String description = approvalVo.getStatus().intValue() == 1 ? "已通过" : "驳回";
        processRecordService.record(approvalVo.getProcessId(), approvalVo.getStatus(), description);

        //计算下一个审批人
        Test test = this.getById(approvalVo.getProcessId());
        List<Task> taskList = this.getCurrentTaskList(test.getProcessInstanceId());
        if (!CollectionUtils.isEmpty(taskList)) {
            List<String> assigneeList = new ArrayList<>();
            for(Task task : taskList) {
                SysUser sysUser = sysUserService.getUserByUserName(task.getAssignee());
                assigneeList.add(sysUser.getName());
            }
            test.setDescription("等待" + StringUtils.join(assigneeList.toArray(), ",") + "审批");
            test.setStatus(1);
        } else {
            if(approvalVo.getStatus().intValue() == 1) {
                test.setDescription("审批完成（同意）");
                test.setStatus(2);
            } else {
                test.setDescription("审批完成（拒绝）");
                test.setStatus(-1);
            }
        }
        //推送消息给申请人
        this.updateById(test);
    }

    @Override
    public IPage<TestVo> findProcessed(Page<Test> pageParam) {
        // 根据当前人的ID查询
        HistoricTaskInstanceQuery query = historyService.createHistoricTaskInstanceQuery().taskAssignee(LoginUserInfoHelper.getUsername()).finished().orderByTaskCreateTime().desc();
        List<HistoricTaskInstance> list = query.listPage((int) ((pageParam.getCurrent() - 1) * pageParam.getSize()), (int) pageParam.getSize());
        long totalCount = query.count();

        List<TestVo> processList = new ArrayList<>();
        for (HistoricTaskInstance item : list) {
            String processInstanceId = item.getProcessInstanceId();
            Test test = this.getOne(new LambdaQueryWrapper<Test>().eq(Test::getProcessInstanceId, processInstanceId));
            TestVo testVo = new TestVo();
            BeanUtils.copyProperties(test, testVo);
            testVo.setTaskId("0");
            processList.add(testVo);
        }
        IPage<TestVo> page = new Page<TestVo>(pageParam.getCurrent(), pageParam.getSize(), totalCount);
        page.setRecords(processList);
        return page;
    }
    @Override
    public IPage<TestVo> findStarted(Page<TestVo> pageParam) {
        TestQueryVo testQueryVo = new TestQueryVo();
        testQueryVo.setUserId(LoginUserInfoHelper.getUserId());
        IPage<TestVo> page = baseMapper.selectPage(pageParam, testQueryVo);
        for (TestVo item : page.getRecords()) {
            item.setTaskId("0");
        }
        return page;
    }

    private void endTask(String taskId) {
        //获取当前任务
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        //获取流程定义模型
        BpmnModel bpmnModel = repositoryService.getBpmnModel(task.getProcessDefinitionId());
        //获取结束节点
        List endEventList = bpmnModel.getMainProcess().findFlowElementsOfType(EndEvent.class);
        // 并行任务可能为null
        if(CollectionUtils.isEmpty(endEventList)) {
            return;
        }
        FlowNode endFlowNode = (FlowNode) endEventList.get(0);
        FlowNode currentFlowNode = (FlowNode) bpmnModel.getMainProcess().getFlowElement(task.getTaskDefinitionKey());

        //  临时保存当前活动的原始方向
        List originalSequenceFlowList = new ArrayList<>();
        originalSequenceFlowList.addAll(currentFlowNode.getOutgoingFlows());
        //  清理活动方向
        currentFlowNode.getOutgoingFlows().clear();

        //  建立新方向
        SequenceFlow newSequenceFlow = new SequenceFlow();
        newSequenceFlow.setId("newSequenceFlowId");
        newSequenceFlow.setSourceFlowElement(currentFlowNode);
        newSequenceFlow.setTargetFlowElement(endFlowNode);
        List newSequenceFlowList = new ArrayList<>();
        newSequenceFlowList.add(newSequenceFlow);
        //  当前节点指向新的方向
        currentFlowNode.setOutgoingFlows(newSequenceFlowList);

        //  完成当前任务
        taskService.complete(task.getId());
    }


    private List<Task> getCurrentTaskList(String processInstanceId) {
        List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).list();
        return tasks;
    }
}
    //

