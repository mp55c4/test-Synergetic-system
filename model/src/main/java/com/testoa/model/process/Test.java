package com.testoa.model.process;

import com.testoa.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "Test")
@TableName("oa_test")
public class Test extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "测试任务key")
	@TableField("test_key")
	private String processCode;

	@ApiModelProperty(value = "用户id")
	@TableField("user_id")
	private Long userId;

	@ApiModelProperty(value = "测试任务模板id")
	@TableField("test_template_id")
	private Long processTemplateId;

	@ApiModelProperty(value = "测试类型id")
	@TableField("test_type_id")
	private Long processTypeId;

	@ApiModelProperty(value = "测试任务标题")
	@TableField("test_title")
	private String title;

	@ApiModelProperty(value = "测试任务描述")
	@TableField("test_description")
	private String description;

	@ApiModelProperty(value = "表单值")
	@TableField("form_Json")
	private String formValues;

	@ApiModelProperty(value = "测试任务实例id")
	@TableField("test_instance_id")
	private String processInstanceId;


	@ApiModelProperty(value = "状态（0：默认 1：审批中 2：审批通过 -1：驳回）")
	@TableField("test_status")
	private Integer status;
}