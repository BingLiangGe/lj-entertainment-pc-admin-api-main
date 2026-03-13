package com.lj.iot.module.system.dal.dataobject.tenant;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @author ykl
 * @since 2023/12/11
 */
@TableName(value = "wx_notice_config", autoResultMap = true)
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WxNotifyConfigDO {

    @TableId(type= IdType.AUTO)
    private Long id;

    private Long tenantId;

    private String templateId;

    private String content;

    private String title;

    private String templateDesc;

    private String appId;

    private Integer type;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /**
     * 最后更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    /**
     * 创建者，目前使用 SysUser 的 id 编号
     *
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @TableField(fill = FieldFill.INSERT, jdbcType = JdbcType.VARCHAR)
    private String creator;
    /**
     * 更新者，目前使用 SysUser 的 id 编号
     *
     * 使用 String 类型的原因是，未来可能会存在非数值的情况，留好拓展性。
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, jdbcType = JdbcType.VARCHAR)
    private String updater;

}
