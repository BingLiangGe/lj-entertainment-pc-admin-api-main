package com.lj.iot.module.system.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lj.iot.framework.common.enums.CommonStatusEnum;
import com.lj.iot.framework.common.exception.ErrorCode;
import com.lj.iot.framework.common.exception.ServiceException;
import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.framework.common.util.collection.CollectionUtils;
import com.lj.iot.framework.common.util.date.DateUtils;
import com.lj.iot.framework.tenant.config.TenantProperties;
import com.lj.iot.framework.tenant.core.context.TenantContextHolder;
import com.lj.iot.framework.tenant.core.util.TenantUtils;
import com.lj.iot.framework.web.core.util.WebFrameworkUtils;
import com.lj.iot.module.system.controller.admin.permission.vo.role.RoleCreateReqVO;
import com.lj.iot.module.system.controller.admin.tenant.vo.tenant.*;
import com.lj.iot.module.system.convert.tenant.TenantConvert;
import com.lj.iot.module.system.dal.dataobject.permission.MenuDO;
import com.lj.iot.module.system.dal.dataobject.permission.RoleDO;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantConfigDO;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantDO;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantPackageDO;
import com.lj.iot.module.system.dal.dataobject.tenant.WxNotifyConfigDO;
import com.lj.iot.module.system.dal.dataobject.user.AdminUserDO;
import com.lj.iot.module.system.dal.dataobject.user.UserAccount;
import com.lj.iot.module.system.dal.mysql.permission.RoleMapper;
import com.lj.iot.module.system.dal.mysql.tenant.TenantConfigMapper;
import com.lj.iot.module.system.dal.mysql.tenant.TenantMapper;
import com.lj.iot.module.system.dal.mysql.tenant.WxNotifyConfigMapper;
import com.lj.iot.module.system.dal.mysql.user.AdminUserMapper;
import com.lj.iot.module.system.dal.mysql.user.AppUserAccountMapper;
import com.lj.iot.module.system.enums.permission.RoleCodeEnum;
import com.lj.iot.module.system.enums.permission.RoleTypeEnum;
import com.lj.iot.module.system.service.component.HotelBizComponent;
import com.lj.iot.module.system.service.permission.MenuService;
import com.lj.iot.module.system.service.permission.PermissionService;
import com.lj.iot.module.system.service.permission.RoleService;
import com.lj.iot.module.system.service.tenant.handler.TenantInfoHandler;
import com.lj.iot.module.system.service.tenant.handler.TenantMenuHandler;
import com.lj.iot.module.system.service.user.AdminUserService;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.lj.iot.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lj.iot.framework.web.core.util.WebFrameworkUtils.getLoginUserId;
import static com.lj.iot.module.system.enums.ErrorCodeConstants.*;
import static java.util.Collections.singleton;

/**
 * 租户 Service 实现类
 *
 * @author geliangbin
 */
@Service
@Validated
@Slf4j
public class TenantServiceImpl implements TenantService {

    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 lj.tenant.enable 配置项，可以关闭多租户的功能，所以这里只能不强制注入
    private TenantProperties tenantProperties;

    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private HotelBizComponent hotelBizComponent;

    @Resource
    private TenantPackageService tenantPackageService;
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private AdminUserService userService;
    @Resource
    private RoleService roleService;
    @Resource
    private MenuService menuService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private RoleMapper roleMapper;
    @Resource
    private TenantConfigMapper tenantConfigMapper;
    @Resource
    private WxNotifyConfigMapper wxNotifyConfigMapper;

    @Override
    public List<Long> getTenantIdList() {
        List<TenantDO> tenants = tenantMapper.selectList();
        return CollectionUtils.convertList(tenants, TenantDO::getId);
    }

    @Override
    public void validTenant(Long id) {
        TenantDO tenant = getTenant(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (tenant.getStatus().equals(CommonStatusEnum.DISABLE.getStatus())) {
            throw exception(TENANT_DISABLE, tenant.getName());
        }
        if (DateUtils.isExpired(tenant.getExpireTime())) {
            throw exception(TENANT_EXPIRE, tenant.getName());
        }
    }

    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    public Long createTenant(TenantCreateReqVO createReqVO) {
        // 校验租户名称是否重复
        validTenantNameDuplicate(createReqVO.getName(), null);

        if(createReqVO.getIndependentApplet()!=null && createReqVO.getIndependentApplet() == 0){
            createReqVO.setAppId("");
            createReqVO.setSecret("");
            createReqVO.setAdapayAppId("");
            createReqVO.setAdapayRsaKey("");
            createReqVO.setAdapayApiKey("");
            createReqVO.setReservationNotifyTempId("");
            createReqVO.setReservationNotifyContent("");
            createReqVO.setOrderNearlyOverNotifyTempId("");
            createReqVO.setOrderNearlyOverNotifyContent("");
            createReqVO.setOrderOverNotifyTempId("");
            createReqVO.setOrderOverNotifyContent("");
        }
        //检查appId是否已被使用,不同商户不能共用appId
        if(StringUtils.isNotBlank(createReqVO.getAppId())){
            long count = tenantConfigMapper.selectCount(new LambdaQueryWrapper<TenantConfigDO>().eq(TenantConfigDO::getAppId,createReqVO.getAppId()));
            if(count > 0){
                throw new ServiceException(-1,"appId重复,已被其他商户绑定使用!");
            }
        }
        // 校验套餐被禁用
        TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(createReqVO.getPackageId());

        // 创建租户
        TenantDO tenant = TenantConvert.INSTANCE.convert(createReqVO);
        tenant.setAccountCount(9999);
        tenantMapper.insert(tenant);

        if(StringUtils.isNotBlank(createReqVO.getAppId())){
            tenantConfigMapper.insert(TenantConfigDO.builder()
                    .tenantId(tenant.getId())
                    .appId(createReqVO.getAppId())
                    .appSecret(createReqVO.getSecret())
                    .adapayAppId(createReqVO.getAdapayAppId())
                    .adapayApiKey(createReqVO.getAdapayApiKey())
                    .adapayRsaKey(createReqVO.getAdapayRsaKey())
                    .spiltOrderType(createReqVO.getSpiltOrderType())
                    .build());
        }

        saveWxNotifyContent(tenant.getId(),createReqVO);

        TenantUtils.execute(tenant.getId(), () -> {
            // 创建角色
            Long roleId = createRole(tenantPackage);
            // 创建用户，并分配角色
            String userId = createUser(roleId, createReqVO,tenant.getId());
            // 修改租户的管理员
            tenantMapper.updateById(new TenantDO().setId(tenant.getId())
                    .setContactUserId(userId)
                    .setContactUsername(createReqVO.getUsername())
            );

            //创建预定义的房务管理员角色
            RoleDO roomRole = RoleDO.builder()
                    .code(RoleCodeEnum.ROOM_ADMIN.getCode())
                    .name(RoleCodeEnum.ROOM_ADMIN.getName())
                    .sort(0)
                    .status(1)
                    .type(RoleTypeEnum.CUSTOM.getType())
                    .remark("房务管理员,code不可更改!")
                    .build();
            roleMapper.insert(roomRole);
        });
        return tenant.getId();
    }

    private String createUser(Long roleId, TenantCreateReqVO createReqVO,Long tenantId) {
        // 创建用户
        String userId = userService.createUser(TenantConvert.INSTANCE.convert02(createReqVO),tenantId);
        // 分配角色
        permissionService.assignUserRole(userId, singleton(roleId));
        return userId;
    }

    private Long createRole(TenantPackageDO tenantPackage) {
        // 创建角色
        RoleCreateReqVO reqVO = new RoleCreateReqVO();
        reqVO.setName(RoleCodeEnum.TENANT_ADMIN.getName()).setCode(RoleCodeEnum.TENANT_ADMIN.getCode())
                .setSort(0).setRemark("系统自动生成");
        Long roleId = roleService.createRole(reqVO, RoleTypeEnum.SYSTEM.getType());
        // 分配权限
        permissionService.assignRoleMenu(roleId, tenantPackage.getMenuIds());
        return roleId;
    }

    @Override
    public void updateTenant(TenantUpdateReqVO updateReqVO) {
        // 校验存在
        TenantDO tenant = tenantMapper.selectById(updateReqVO.getId());
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if(updateReqVO.getIndependentApplet()!=null && updateReqVO.getIndependentApplet() == 0){
            updateReqVO.setAppId("");
            updateReqVO.setSecret("");
            updateReqVO.setAdapayAppId("");
            updateReqVO.setAdapayRsaKey("");
            updateReqVO.setAdapayApiKey("");
            updateReqVO.setReservationNotifyTempId("");
            updateReqVO.setReservationNotifyContent("");
            updateReqVO.setOrderNearlyOverNotifyTempId("");
            updateReqVO.setOrderNearlyOverNotifyContent("");
            updateReqVO.setOrderOverNotifyTempId("");
            updateReqVO.setOrderOverNotifyContent("");
        }
        //检查appId是否已被使用,不同商户不能共用appId
        if(StringUtils.isNotBlank(updateReqVO.getAppId())){
            long count = tenantConfigMapper.selectCount(new LambdaQueryWrapper<TenantConfigDO>()
                    .ne(TenantConfigDO::getTenantId,tenant.getId())
                    .eq(TenantConfigDO::getAppId,updateReqVO.getAppId()));
            if(count > 0){
                throw new ServiceException(-1,"appId重复,已被其他商户绑定使用!");
            }
        }
        if (isSystemTenant(tenant)) {
            updateReqVO.setPackageId(0L);
        }

        if(StringUtils.isNotBlank(updateReqVO.getNewPassword())){
           //这边只能更新当前登录用户所在商户的用户，需要hotel-sys处理
            hotelBizComponent.updatePassword(tenant.getContactUserId(),passwordEncoder.encode(updateReqVO.getNewPassword()));
        }
        //TenantDO tenant = validateUpdateTenant(updateReqVO.getId());
        // 校验租户名称是否重复
        validTenantNameDuplicate(updateReqVO.getName(), updateReqVO.getId());
        // 校验套餐被禁用
        if (!isSystemTenant(tenant)) {
            TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(updateReqVO.getPackageId());
            // 如果套餐发生变化，则修改其角色的权限
            if (ObjectUtil.notEqual(tenant.getPackageId(), updateReqVO.getPackageId())) {
                updateTenantRoleMenu(tenant.getId(), tenantPackage.getMenuIds());
            }
        }
        // 更新租户
        TenantDO updateObj = TenantConvert.INSTANCE.convert(updateReqVO);
        tenantMapper.updateById(updateObj);

        if(StringUtils.isBlank(updateReqVO.getAppId())){
            tenantConfigMapper.delete(new LambdaQueryWrapper<TenantConfigDO>().eq(TenantConfigDO::getTenantId,updateReqVO.getId()));
        }else{
            TenantConfigDO tenantConfigDO = tenantConfigMapper.selectOne(new LambdaQueryWrapper<TenantConfigDO>().eq(TenantConfigDO::getTenantId,updateReqVO.getId()));
            if(tenantConfigDO != null){
                tenantConfigMapper.updateById(TenantConfigDO.builder()
                        .id(tenantConfigDO.getId())
                        .tenantId(tenant.getId())
                        .appId(updateReqVO.getAppId())
                        .appSecret(updateReqVO.getSecret())
                        .adapayAppId(updateReqVO.getAdapayAppId())
                        .adapayApiKey(updateReqVO.getAdapayApiKey())
                        .adapayRsaKey(updateReqVO.getAdapayRsaKey())
                        .spiltOrderType(updateReqVO.getSpiltOrderType())
                        .build());
            }else{
                tenantConfigMapper.insert(TenantConfigDO.builder()
                        .tenantId(tenant.getId())
                        .appId(updateReqVO.getAppId())
                        .appSecret(updateReqVO.getSecret())
                        .adapayAppId(updateReqVO.getAdapayAppId())
                        .adapayApiKey(updateReqVO.getAdapayApiKey())
                        .adapayRsaKey(updateReqVO.getAdapayRsaKey())
                        .spiltOrderType(updateReqVO.getSpiltOrderType())
                        .build());
            }
        }
        saveWxNotifyContent(tenant.getId(),updateReqVO);
    }

    private void saveWxNotifyContent(Long tenantId,TenantBaseVO vo){
        //1:预定成功提醒，2：剩余15分钟提醒，3：订单结束提醒
        WxNotifyConfigDO reservationNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId,tenantId)
                .eq(WxNotifyConfigDO::getType,1)
        );
        if(reservationNotify == null){
            wxNotifyConfigMapper.insert(WxNotifyConfigDO.builder()
                    .appId(vo.getAppId())
                    .tenantId(tenantId)
                    .templateId(vo.getReservationNotifyTempId())
                    .type(1)
                    .title("预约提醒通知")
                    .templateDesc("预约提醒通知")
                    .content(StringUtils.isBlank(vo.getReservationNotifyContent()) ?
                            "若因事迟到，迟到部分时间不延期不退还！":
                            vo.getReservationNotifyContent())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .creator(getLoginUserId())
                    .updater(getLoginUserId())
                    .build());
        }else{
            reservationNotify.setTemplateId(vo.getReservationNotifyTempId());
            reservationNotify.setAppId(vo.getAppId());
            reservationNotify.setContent(StringUtils.isBlank(vo.getReservationNotifyContent()) ?
                    "若因事迟到，迟到部分时间不延期不退还！":
                    vo.getReservationNotifyContent());
            reservationNotify.setUpdateTime(LocalDateTime.now());
            reservationNotify.setUpdater(getLoginUserId());
            wxNotifyConfigMapper.updateById(reservationNotify);
        }

        WxNotifyConfigDO orderNearlyNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId,tenantId)
                .eq(WxNotifyConfigDO::getType,2)
        );
        if(orderNearlyNotify == null){
            wxNotifyConfigMapper.insert(WxNotifyConfigDO.builder()
                    .appId(vo.getAppId())
                    .tenantId(tenantId)
                    .templateId(vo.getOrderNearlyOverNotifyTempId())
                    .type(2)
                    .title("预约即将结束提醒")
                    .templateDesc("预约即将结束提醒")
                    .content(StringUtils.isBlank(vo.getOrderNearlyOverNotifyContent()) ?
                            "预约时间剩余15分钟结束，如需续时请及时预约！":
                            vo.getOrderNearlyOverNotifyContent())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .creator(getLoginUserId())
                    .updater(getLoginUserId())
                    .build());
        }else{
            orderNearlyNotify.setTemplateId(vo.getOrderNearlyOverNotifyTempId());
            orderNearlyNotify.setAppId(vo.getAppId());
            orderNearlyNotify.setContent(StringUtils.isBlank(vo.getOrderNearlyOverNotifyContent()) ?
                    "预约时间剩余15分钟结束，如需续时请及时预约！":
                    vo.getOrderNearlyOverNotifyContent());
            orderNearlyNotify.setUpdateTime(LocalDateTime.now());
            orderNearlyNotify.setUpdater(getLoginUserId());
            wxNotifyConfigMapper.updateById(orderNearlyNotify);
        }

        WxNotifyConfigDO orderOverNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId,tenantId)
                .eq(WxNotifyConfigDO::getType,3)
        );

        if(orderOverNotify == null){
            wxNotifyConfigMapper.insert(WxNotifyConfigDO.builder()
                    .appId(vo.getAppId())
                    .tenantId(tenantId)
                    .templateId(vo.getOrderOverNotifyTempId())
                    .type(3)
                    .title("订单结束提醒")
                    .templateDesc("订单结束提醒")
                    .content(StringUtils.isBlank(vo.getOrderOverNotifyContent()) ?
                            "预约时间已结束，离店请带走随身物品！":
                            vo.getOrderOverNotifyContent())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .creator(getLoginUserId())
                    .updater(getLoginUserId())
                    .build());
        }else{
            orderOverNotify.setTemplateId(vo.getOrderOverNotifyTempId());
            orderOverNotify.setAppId(vo.getAppId());
            orderOverNotify.setContent(StringUtils.isBlank(vo.getOrderOverNotifyContent()) ?
                    "预约时间已结束，离店请带走随身物品！":
                    vo.getOrderOverNotifyContent());
            orderOverNotify.setUpdateTime(LocalDateTime.now());
            orderOverNotify.setUpdater(getLoginUserId());
            wxNotifyConfigMapper.updateById(orderOverNotify);
        }

    }

    private void validTenantNameDuplicate(String name, Long id) {
        TenantDO tenant = tenantMapper.selectByName(name);
        if (tenant == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同名字的租户
        if (id == null) {
            throw exception(TENANT_NAME_DUPLICATE, name);
        }
        if (!tenant.getId().equals(id)) {
            throw exception(TENANT_NAME_DUPLICATE, name);
        }
    }

    @Override
    @DSTransactional
    public void updateTenantRoleMenu(Long tenantId, Set<Long> menuIds) {
        TenantUtils.execute(tenantId, () -> {
            // 获得所有角色
            List<RoleDO> roles = roleService.getRoleList();
            roles.forEach(role -> Assert.isTrue(tenantId.equals(role.getTenantId()), "角色({}/{}) 租户不匹配",
                    role.getId(), role.getTenantId(), tenantId)); // 兜底校验
            // 重新分配每个角色的权限
            roles.forEach(role -> {
                // 如果是租户管理员，重新分配其权限为租户套餐的权限
                if (Objects.equals(role.getCode(), RoleCodeEnum.TENANT_ADMIN.getCode())) {
                    permissionService.assignRoleMenu(role.getId(), menuIds);
                    log.info("[updateTenantRoleMenu][租户管理员({}/{}) 的权限修改为({})]", role.getId(), role.getTenantId(), menuIds);
                    return;
                }
                // 如果是其他角色，则去掉超过套餐的权限
                Set<Long> roleMenuIds = permissionService.getRoleMenuListByRoleId(role.getId());
                roleMenuIds = CollUtil.intersectionDistinct(roleMenuIds, menuIds);
                permissionService.assignRoleMenu(role.getId(), roleMenuIds);
                log.info("[updateTenantRoleMenu][角色({}/{}) 的权限修改为({})]", role.getId(), role.getTenantId(), roleMenuIds);
            });
        });
    }

    @Override
    @DSTransactional
    public void deleteTenant(Long id) {
        // 校验存在
        validateUpdateTenant(id);

        if(!hotelBizComponent.deleteTenant(id)){
            throw exception(new ErrorCode(-1,"商户删除失败!请确认商户下是否还有酒店!删除商户下的酒店后才可删除商户!"));
        }
        // 删除
        wxNotifyConfigMapper.delete(new LambdaQueryWrapper<WxNotifyConfigDO>().eq(WxNotifyConfigDO::getTenantId,id));
        tenantConfigMapper.delete(new LambdaQueryWrapper<TenantConfigDO>().eq(TenantConfigDO::getTenantId,id));
        tenantMapper.deleteById(id);
    }

    private TenantDO validateUpdateTenant(Long id) {
        TenantDO tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        // 内置租户，不允许删除
        if (isSystemTenant(tenant)) {
            throw exception(TENANT_CAN_NOT_UPDATE_SYSTEM);
        }
        return tenant;
    }

    @Override
    public TenantDO getTenant(Long id) {
        return tenantMapper.selectById(id);
    }

    @Override
    public PageResult<TenantDO> getTenantPage(TenantPageReqVO pageReqVO,Long tenantId) {

        if(permissionService.isSuperAdmin(getLoginUserId())){
            tenantId = null;
        }
        return tenantMapper.selectPage(pageReqVO,tenantId);
    }

    @Override
    public List<TenantDO> getTenantList(TenantExportReqVO exportReqVO) {
        return tenantMapper.selectList(exportReqVO);
    }

    @Override
    public TenantDO getTenantByName(String name) {
        return tenantMapper.selectByName(name);
    }

    @Override
    public Long getTenantCountByPackageId(Long packageId) {
        return tenantMapper.selectCountByPackageId(packageId);
    }

    @Override
    public List<TenantDO> getTenantListByPackageId(Long packageId) {
        return tenantMapper.selectListByPackageId(packageId);
    }

    @Override
    public void handleTenantInfo(TenantInfoHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 获得租户
        TenantDO tenant = getTenant(TenantContextHolder.getRequiredTenantId());
        // 执行处理器
        handler.handle(tenant);
    }

    @Override
    public void handleTenantMenu(TenantMenuHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 获得租户，然后获得菜单
        TenantDO tenant = getTenant(TenantContextHolder.getRequiredTenantId());
        Set<Long> menuIds;
        if (isSystemTenant(tenant)) { // 系统租户，菜单是全量的
            menuIds = CollectionUtils.convertSet(menuService.getMenuList(), MenuDO::getId);
        } else {
            menuIds = tenantPackageService.getTenantPackage(tenant.getPackageId()).getMenuIds();
        }
        // 执行处理器
        handler.handle(menuIds);
    }

    private static boolean isSystemTenant(TenantDO tenant) {
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

    private boolean isTenantDisable() {
        return tenantProperties == null || Boolean.FALSE.equals(tenantProperties.getEnable());
    }

}
