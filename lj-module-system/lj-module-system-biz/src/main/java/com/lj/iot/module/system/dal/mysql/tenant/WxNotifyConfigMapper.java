package com.lj.iot.module.system.dal.mysql.tenant;

import com.lj.iot.framework.mybatis.core.mapper.BaseMapperX;
import com.lj.iot.module.system.dal.dataobject.tenant.WxNotifyConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author ykl
 * @since 2023/12/11
 */
@Mapper
public interface WxNotifyConfigMapper extends BaseMapperX<WxNotifyConfigDO> {
}
