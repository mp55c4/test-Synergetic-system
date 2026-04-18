package com.testoa.model.system;

import com.testoa.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "菜单")
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
	
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "父级菜单权限id")
	@TableField("parent_id")
	private Long parentId;

	@ApiModelProperty(value = "菜单权限名称")
	@TableField("menu_name")
	private String name;

	@ApiModelProperty(value = "层级编号")
	@TableField("menu_type")
	private Integer type;

	@ApiModelProperty(value = "菜单路由")
	@TableField("router_path")
	private String path;

	@ApiModelProperty(value = "完整路径")
	@TableField("component")
	private String component;

	@ApiModelProperty(value = "权限标识")
	@TableField("permnents")
	private String perms;

	@ApiModelProperty(value = "图标")
	@TableField("menu_icon")
	private String icon;

	@ApiModelProperty(value = "排序值")
	@TableField("sort")
	private Integer sortValue;

	@ApiModelProperty(value = "菜单状态")
	@TableField("menu_status")
	private Integer status;

	// 下级列表
	@TableField(exist = false)
	private List<SysMenu> children;
	//是否选中
	@TableField(exist = false)
	private boolean isSelect;
}

