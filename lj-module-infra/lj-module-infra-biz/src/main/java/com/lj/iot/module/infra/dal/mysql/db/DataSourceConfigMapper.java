package com.lj.iot.module.infra.dal.mysql.db;

import com.lj.iot.framework.mybatis.core.mapper.BaseMapperX;
import com.lj.iot.module.infra.dal.dataobject.db.DataSourceConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据源配置 Mapper
 *
 * @author geliangbin
 */
@Mapper
public interface DataSourceConfigMapper extends BaseMapperX<DataSourceConfigDO> {
}
