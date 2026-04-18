package com.testoa.model.process;

import com.testoa.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "TestType")
@TableName("oa_test_type")
public class TestType extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "类型名称")
	@TableField("test_type_name")
	private String name;

	@ApiModelProperty(value = "描述")
	@TableField("test_description")
	private String description;

	@TableField(exist = false)
	private List<TestTemplate> testTemplateList;
}