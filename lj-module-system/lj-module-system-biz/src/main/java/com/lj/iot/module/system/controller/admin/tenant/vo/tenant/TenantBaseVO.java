package com.lj.iot.module.system.controller.admin.tenant.vo.tenant;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * 商户 Base VO，提供给添加、修改、详细的子 VO 使用
 * 如果子 VO 存在差异的字段，请不要添加到这里，影响 Swagger 文档生成
 */
@Data
public class TenantBaseVO {

    @Schema(description = "商户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "岭捷")
    @NotNull(message = "商户名不能为空")
    private String name;

    @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    @NotNull(message = "联系人不能为空")
    private String contactName;

    @Schema(description = "联系手机", example = "15601691300")
    @NotNull(message = "联系人不能为空")
    private String contactMobile;

    @Schema(description = "商户开启状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商户开启状态不可为空")
    private Integer status;

    @Schema(description = "绑定域名", example = "https://www.lj.iot")
    private String domain;

    @Schema(description = "商户套餐编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商户套餐编号不能为空")
    private Long packageId;

    @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "过期时间不能为空")
    private LocalDateTime expireTime;

    @Schema(description = "账号数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    //@NotNull(message = "账号数量不能为空")
    private Integer accountCount;

    private String customerServiceHotline;

    @ApiModelProperty("是否绑定独立小程序 0-不绑定 1-绑定,当绑定独立小程序的时候数据需要单独隔离")
    private Integer independentApplet;

    @ApiModelProperty("绑定独立小程序的时候,对应的appId")
    private String appId;
    @ApiModelProperty("绑定独立小程序的时候,对应的secret")
    private String secret;

    @ApiModelProperty("adapay支付的appId")
    private String adapayAppId;
    @ApiModelProperty("adapay支付的apiKey")
    private String adapayApiKey;
    @ApiModelProperty("adapay支付rsa key")
    private String adapayRsaKey;

    @ApiModelProperty("预约提醒通知模版")
    private String reservationNotifyTempId;
    @ApiModelProperty("预约即将结束提醒模版")
    private String orderNearlyOverNotifyTempId;
    @ApiModelProperty("订单结束提醒模版")
    private String orderOverNotifyTempId;

    @ApiModelProperty("预约提醒-温馨提示内容")
    private String reservationNotifyContent;
    @ApiModelProperty("预约即将结束-温馨提示内容")
    private String orderNearlyOverNotifyContent;
    @ApiModelProperty("订单结束提醒-温馨提示内容")
    private String orderOverNotifyContent;

    @ApiModelProperty("分账类型 1-延时分账 2-不分账")
    private Integer spiltOrderType;


}
