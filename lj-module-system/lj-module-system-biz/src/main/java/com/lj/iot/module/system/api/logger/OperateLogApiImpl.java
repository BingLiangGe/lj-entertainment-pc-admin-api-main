package com.lj.iot.module.system.api.logger;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.api.logger.dto.OperateLogCreateReqDTO;
import com.lj.iot.module.system.service.logger.OperateLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

@RestController 
@Validated
public class OperateLogApiImpl implements OperateLogApi {

    @Resource
    private OperateLogService operateLogService;

    @Override
    public CommonResult<Boolean> createOperateLog(OperateLogCreateReqDTO createReqDTO) {
        operateLogService.createOperateLog(createReqDTO);
        return success(true);
    }

}
