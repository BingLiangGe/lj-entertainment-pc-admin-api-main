package com.lj.ito.framework.sms.core.client.impl.debug;

import com.lj.iot.framework.common.exception.ErrorCode;
import com.lj.iot.framework.common.exception.enums.GlobalErrorCodeConstants;
import com.lj.ito.framework.sms.core.client.SmsCodeMapping;
import com.lj.ito.framework.sms.core.enums.SmsFrameworkErrorCodeConstants;

import java.util.Objects;

/**
 * 钉钉的 SmsCodeMapping 实现类
 *
 * @author geliangbin
 */
public class DebugDingTalkCodeMapping implements SmsCodeMapping {

    @Override
    public ErrorCode apply(String apiCode) {
        return Objects.equals(apiCode, "0") ? GlobalErrorCodeConstants.SUCCESS : SmsFrameworkErrorCodeConstants.SMS_UNKNOWN;
    }

}
