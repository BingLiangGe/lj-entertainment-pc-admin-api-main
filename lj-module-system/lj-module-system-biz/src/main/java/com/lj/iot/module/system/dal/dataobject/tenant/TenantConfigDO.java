package com.lj.iot.module.system.dal.dataobject.tenant;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author ykl
 * @since 2023/12/11
 */
@TableName(value = "wx_config", autoResultMap = true)
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TenantConfigDO {

    @TableId(type= IdType.AUTO)
    private Long id;

    @ApiModelProperty("绑定独立小程序的时候,对应的appId")
    private String appId;
    @ApiModelProperty("绑定独立小程序的时候,对应的secret")
    private String appSecret;

    @ApiModelProperty("adapay支付的appId")
    private String adapayAppId;
    @ApiModelProperty("adapay支付的apiKey")
    private String adapayApiKey;
    @ApiModelProperty("adapay支付rsa key")
    private String adapayRsaKey;

    @ApiModelProperty("分账类型 1-延时分账 2-不分账")
    private Integer spiltOrderType;

    private Long tenantId;

}
