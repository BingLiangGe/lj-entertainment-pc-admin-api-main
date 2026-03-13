package com.lj.iot.module.system.dal.mysql.tenant;

import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.framework.mybatis.core.mapper.BaseMapperX;
import com.lj.iot.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lj.iot.module.system.controller.admin.tenant.vo.tenant.TenantExportReqVO;
import com.lj.iot.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 租户 Mapper
 *
 * @author geliangbin
 */
@Mapper
public interface TenantMapper extends BaseMapperX<TenantDO> {

    default PageResult<TenantDO> selectPage(TenantPageReqVO reqVO,Long tenantId) {
        reqVO.setAll(reqVO.getAll() == null ? 0 : reqVO.getAll());//默认为0，只获取 自身+非独立商户
        return selectPage(reqVO, new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eq(tenantId != null,TenantDO::getId,tenantId)
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime())
                .and(tenantId == null && reqVO.getAll() == 0 ,qw->qw.eq(TenantDO::getId,1).or().eq(TenantDO::getIndependentApplet,0))
                .orderByDesc(TenantDO::getId));
    }

    default List<TenantDO> selectList(TenantExportReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TenantDO::getId));
    }

    default TenantDO selectByName(String name) {
        return selectOne(TenantDO::getName, name);
    }

    default Long selectCountByPackageId(Long packageId) {
        return selectCount(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByPackageId(Long packageId) {
        return selectList(TenantDO::getPackageId, packageId);
    }

}
