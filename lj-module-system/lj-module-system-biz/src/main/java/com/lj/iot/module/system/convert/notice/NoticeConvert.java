package com.lj.iot.module.system.convert.notice;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.module.system.controller.admin.notice.vo.NoticeCreateReqVO;
import com.lj.iot.module.system.controller.admin.notice.vo.NoticeRespVO;
import com.lj.iot.module.system.controller.admin.notice.vo.NoticeUpdateReqVO;
import com.lj.iot.module.system.dal.dataobject.notice.NoticeDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface NoticeConvert {

    NoticeConvert INSTANCE = Mappers.getMapper(NoticeConvert.class);

    PageResult<NoticeRespVO> convertPage(PageResult<NoticeDO> page);

    NoticeRespVO convert(NoticeDO bean);

    NoticeDO convert(NoticeUpdateReqVO bean);

    NoticeDO convert(NoticeCreateReqVO bean);

}
