package com.lj.iot.module.system.api.sms;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.api.sms.dto.code.SmsCodeSendReqDTO;
import com.lj.iot.module.system.api.sms.dto.code.SmsCodeUseReqDTO;
import com.lj.iot.module.system.api.sms.dto.code.SmsCodeValidateReqDTO;
import com.lj.iot.module.system.service.sms.SmsCodeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

@RestController 
@Validated
public class SmsCodeApiImpl implements SmsCodeApi {

    @Resource
    private SmsCodeService smsCodeService;

    @Override
    public CommonResult<Boolean> sendSmsCode(SmsCodeSendReqDTO reqDTO) {
        smsCodeService.sendSmsCode(reqDTO);
        return success(true);
    }

    @Override
    public CommonResult<Boolean> useSmsCode(SmsCodeUseReqDTO reqDTO) {
        smsCodeService.useSmsCode(reqDTO);
        return success(true);
    }

    @Override
    public CommonResult<Boolean> validateSmsCode(SmsCodeValidateReqDTO reqDTO) {
        smsCodeService.validateSmsCode(reqDTO);
        return success(true);
    }

}
