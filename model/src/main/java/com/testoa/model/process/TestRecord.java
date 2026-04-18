package com.testoa.model.process;

import com.testoa.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "TestRecord")
@TableName("oa_test_record")
public class TestRecord extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "测试任务流程id")
	@TableField("test_id")
	private Long processId;

	@ApiModelProperty(value = "测试任务描述")
	@TableField("test_description")
	private String description;

	@ApiModelProperty(value = "测试任务状态")
	@TableField("test_status")
	private Integer status;

	@ApiModelProperty(value = "操作用户id")
	@TableField("operate_user_id")
	private Long operateUserId;

	@ApiModelProperty(value = "操作用户")
	@TableField("operate_user")
	private String operateUser;

}