package com.lj.iot.module.infra.convert.logger;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.module.infra.api.logger.dto.ApiErrorLogCreateReqDTO;
import com.lj.iot.module.infra.controller.admin.logger.vo.apierrorlog.ApiErrorLogExcelVO;
import com.lj.iot.module.infra.controller.admin.logger.vo.apierrorlog.ApiErrorLogRespVO;
import com.lj.iot.module.infra.dal.dataobject.logger.ApiErrorLogDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * API 错误日志 Convert
 *
 * @author geliangbin
 */
@Mapper
public interface ApiErrorLogConvert {

    ApiErrorLogConvert INSTANCE = Mappers.getMapper(ApiErrorLogConvert.class);

    ApiErrorLogRespVO convert(ApiErrorLogDO bean);

    PageResult<ApiErrorLogRespVO> convertPage(PageResult<ApiErrorLogDO> page);

    List<ApiErrorLogExcelVO> convertList02(List<ApiErrorLogDO> list);

    ApiErrorLogDO convert(ApiErrorLogCreateReqDTO bean);

}
