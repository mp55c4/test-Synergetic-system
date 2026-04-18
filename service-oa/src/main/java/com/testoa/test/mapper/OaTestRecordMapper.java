package com.testoa.test.mapper;

import com.testoa.model.process.TestRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 审批记录 Mapper 接口
 * </p>
 *
 * @author atguigu
 * @since 2024-05-01
 */
@Mapper
public interface OaTestRecordMapper extends BaseMapper<TestRecord> {

}
