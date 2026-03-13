package com.lj.iot.module.system.convert.social;

import com.lj.iot.module.system.api.social.dto.SocialUserBindReqDTO;
import com.lj.iot.module.system.api.social.dto.SocialUserUnbindReqDTO;
import com.lj.iot.module.system.controller.admin.socail.vo.SocialUserBindReqVO;
import com.lj.iot.module.system.controller.admin.socail.vo.SocialUserUnbindReqVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SocialUserConvert {

    SocialUserConvert INSTANCE = Mappers.getMapper(SocialUserConvert.class);

    SocialUserBindReqDTO convert(String userId, Integer userType, SocialUserBindReqVO reqVO);

    SocialUserUnbindReqDTO convert(String userId, Integer userType, SocialUserUnbindReqVO reqVO);

}
