package com.testoa.test.mapper;

import com.testoa.model.process.Test;
import com.testoa.vo.test.TestQueryVo;
import com.testoa.vo.test.TestVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 审批类型 Mapper 接口
 * </p>
 *
 * @author atguigu
 * @since 2024-04-29
 */
@Mapper
public interface OaTestMapper extends BaseMapper<Test> {
    IPage<TestVo> selectPage(Page<TestVo> pageParam, @Param("vo") TestQueryVo testQueryVo);
    IPage<TestVo> selectPage1(Page<TestVo> pageParam);

}
