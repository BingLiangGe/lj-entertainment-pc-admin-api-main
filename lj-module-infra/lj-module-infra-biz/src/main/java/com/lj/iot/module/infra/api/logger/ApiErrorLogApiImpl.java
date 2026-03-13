package com.lj.iot.module.infra.api.logger;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.infra.api.logger.dto.ApiErrorLogCreateReqDTO;
import com.lj.iot.module.infra.service.logger.ApiErrorLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

@RestController 
@Validated
public class ApiErrorLogApiImpl implements ApiErrorLogApi {

    @Resource
    private ApiErrorLogService apiErrorLogService;

    @Override
    public CommonResult<Boolean> createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        apiErrorLogService.createApiErrorLog(createDTO);
        return success(true);
    }

}
