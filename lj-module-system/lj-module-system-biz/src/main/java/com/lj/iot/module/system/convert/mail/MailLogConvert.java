package com.lj.iot.module.system.convert.mail;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.module.system.controller.admin.mail.vo.log.MailLogRespVO;
import com.lj.iot.module.system.dal.dataobject.mail.MailLogDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface MailLogConvert {

    MailLogConvert INSTANCE = Mappers.getMapper(MailLogConvert.class);

    PageResult<MailLogRespVO> convertPage(PageResult<MailLogDO> pageResult);

    MailLogRespVO convert(MailLogDO bean);

}
