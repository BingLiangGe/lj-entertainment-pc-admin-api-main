package com.lj.iot.module.system.dal.mysql.user;

import com.github.yulichang.base.MPJBaseMapper;
import com.lj.iot.module.system.dal.dataobject.user.UserAccount;
import org.apache.ibatis.annotations.Mapper;

/**
 *
 * Mapper 接口
 *
 *
 * @author xm
 * @since 2022-07-13
 */
@Mapper
public interface AppUserAccountMapper extends MPJBaseMapper<UserAccount> {

}
