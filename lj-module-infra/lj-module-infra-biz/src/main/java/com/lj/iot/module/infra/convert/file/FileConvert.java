package com.lj.iot.module.infra.convert.file;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.module.infra.controller.admin.file.vo.file.FileRespVO;
import com.lj.iot.module.infra.dal.dataobject.file.FileDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface FileConvert {

    FileConvert INSTANCE = Mappers.getMapper(FileConvert.class);

    FileRespVO convert(FileDO bean);

    PageResult<FileRespVO> convertPage(PageResult<FileDO> page);

}
