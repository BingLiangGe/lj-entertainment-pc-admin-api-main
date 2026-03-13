package com.lj.iot.module.infra.convert.config;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.module.infra.controller.admin.config.vo.ConfigCreateReqVO;
import com.lj.iot.module.infra.controller.admin.config.vo.ConfigExcelVO;
import com.lj.iot.module.infra.controller.admin.config.vo.ConfigRespVO;
import com.lj.iot.module.infra.controller.admin.config.vo.ConfigUpdateReqVO;
import com.lj.iot.module.infra.dal.dataobject.config.ConfigDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ConfigConvert {

    ConfigConvert INSTANCE = Mappers.getMapper(ConfigConvert.class);

    PageResult<ConfigRespVO> convertPage(PageResult<ConfigDO> page);

    @Mapping(source = "configKey", target = "key")
    ConfigRespVO convert(ConfigDO bean);

    @Mapping(source = "key", target = "configKey")
    ConfigDO convert(ConfigCreateReqVO bean);

    ConfigDO convert(ConfigUpdateReqVO bean);

    @Mapping(source = "configKey", target = "key")
    List<ConfigExcelVO> convertList(List<ConfigDO> list);

}
