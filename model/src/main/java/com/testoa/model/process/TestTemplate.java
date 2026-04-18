package com.testoa.model.process;

import com.testoa.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "testTemplate")
@TableName("oa_test_template")
public class TestTemplate extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "模板名称")
	@TableField("test_template_name")
	private String name;

	@ApiModelProperty(value = "测试环境")
	@TableField("test_em")
	private String testEm;

	@ApiModelProperty(value = "processTypeId")
	@TableField("test_type_id")
	private Long processTypeId;

	@ApiModelProperty(value = "表单属性")
	@TableField("form_properties")
	private String formProps;

	@ApiModelProperty(value = "表单选项")
	@TableField("form_options")
	private String formOptions;

	@ApiModelProperty(value = "描述")
	@TableField("test_template_description")
	private String description;

	@ApiModelProperty(value = "流程定义key")
	@TableField("test_definition_key")
	private String processDefinitionKey;

	@ApiModelProperty(value = "流程定义上传路process_model_id")
	@TableField("test_definition_path")
	private String processDefinitionPath;

	@ApiModelProperty(value = "流程定义模型id")
	@TableField("test_model_id")
	private String processModelId;

	@ApiModelProperty(value = "状态")
	@TableField("test_status")
	private Integer status;

	@TableField(exist = false)
	private String processTypeName;
}