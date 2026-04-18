package com.testoa.oper.service;

import com.testoa.common.result.Result;
import com.testoa.model.system.SysOperLog;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * <p>
 * 操作日志记录 服务类
 * </p>
 *
 * @author atguigu
 * @since 2024-05-05
 */
public interface SysOperLogService extends IService<SysOperLog> {

    void saveOperLog(HttpServletRequest request, Result<Result> result) throws IOException;
}
