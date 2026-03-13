package com.lj.iot.module.system.api.notify.notify;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.api.notify.NotifyMessageSendApi;
import com.lj.iot.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import com.lj.iot.module.system.service.notify.NotifySendService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

/**
 * @author geliangbin
 */
@RestController
@Validated
public class NotifyMessageSendApiImpl implements NotifyMessageSendApi {

    @Resource
    private NotifySendService notifySendService;

    @Override
    public CommonResult<Long> sendSingleMessageToAdmin(NotifySendSingleToUserReqDTO reqDTO) {
        return success(notifySendService.sendSingleNotifyToAdmin(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams()));
    }

    @Override
    public CommonResult<Long> sendSingleMessageToMember(NotifySendSingleToUserReqDTO reqDTO) {
        return success(notifySendService.sendSingleNotifyToMember(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams()));
    }

}
