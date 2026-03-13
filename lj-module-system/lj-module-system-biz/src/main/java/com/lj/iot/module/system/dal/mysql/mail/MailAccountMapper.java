package com.lj.iot.module.system.dal.mysql.mail;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.framework.mybatis.core.mapper.BaseMapperX;
import com.lj.iot.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lj.iot.module.system.controller.admin.mail.vo.account.MailAccountPageReqVO;
import com.lj.iot.module.system.dal.dataobject.mail.MailAccountDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailAccountMapper extends BaseMapperX<MailAccountDO> {

    default PageResult<MailAccountDO> selectPage(MailAccountPageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<MailAccountDO>()
                .likeIfPresent(MailAccountDO::getMail, pageReqVO.getMail())
                .likeIfPresent(MailAccountDO::getUsername , pageReqVO.getUsername()));
    }

}
