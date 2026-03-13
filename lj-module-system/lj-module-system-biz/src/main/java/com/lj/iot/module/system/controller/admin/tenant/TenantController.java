package com.lj.iot.module.system.controller.admin.tenant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.framework.common.pojo.PageResult;
import com.lj.iot.framework.excel.core.util.ExcelUtils;
import com.lj.iot.framework.operatelog.core.annotations.OperateLog;
import com.lj.iot.module.system.controller.admin.tenant.vo.tenant.*;
import com.lj.iot.module.system.convert.tenant.TenantConvert;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantConfigDO;
import com.lj.iot.module.system.dal.dataobject.tenant.TenantDO;
import com.lj.iot.module.system.dal.dataobject.tenant.WxNotifyConfigDO;
import com.lj.iot.module.system.dal.mysql.tenant.TenantConfigMapper;
import com.lj.iot.module.system.dal.mysql.tenant.WxNotifyConfigMapper;
import com.lj.iot.module.system.service.tenant.TenantService;
import com.lj.iot.module.system.util.HeaderConstant;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static com.lj.iot.framework.common.pojo.CommonResult.success;
import static com.lj.iot.framework.operatelog.core.enums.OperateTypeEnum.EXPORT;

/**
 * @author geliangbin
 */
@Tag(name = "管理后台 - 商户")
@RestController
@RequestMapping("/system/tenant")
@Slf4j
public class TenantController {

    @Resource
    private TenantService tenantService;
    @Resource
    private TenantConfigMapper tenantConfigMapper;
    @Resource
    private WxNotifyConfigMapper wxNotifyConfigMapper;

    @GetMapping("/get-id-by-name")
    @PermitAll
    @Operation(summary = "使用商户名，获得商户编号", description = "登录界面，根据用户的商户名，获得商户编号")
    @Parameter(name = "name", description = "商户名", required = true, example = "1024")
    public CommonResult<Long> getTenantIdByName(@RequestParam("name") String name) {
        TenantDO tenantDO = tenantService.getTenantByName(name);
        return success(tenantDO != null ? tenantDO.getId() : null);
    }

    @PostMapping("/create")
    @Operation(summary = "创建商户")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    public CommonResult<Long> createTenant(@Valid @RequestBody TenantCreateReqVO createReqVO) {
        return success(tenantService.createTenant(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商户")
    @PreAuthorize("@ss.hasPermission('system:tenant:update')")
    public CommonResult<Boolean> updateTenant(@Valid @RequestBody TenantUpdateReqVO updateReqVO) {
        tenantService.updateTenant(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:tenant:delete')")
    public CommonResult<Boolean> deleteTenant(@RequestParam("id") Long id) {
        tenantService.deleteTenant(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<TenantRespVO> getTenant(@RequestParam("id") Long id) {
        TenantDO tenant = tenantService.getTenant(id);
        TenantRespVO ret = TenantConvert.INSTANCE.convert(tenant);
        ret.setUsername(tenant.getContactUsername());
        TenantConfigDO tenantConfigDO = tenantConfigMapper.selectOne(new LambdaQueryWrapper<TenantConfigDO>().eq(TenantConfigDO::getTenantId, id));
        if (tenantConfigDO != null) {
            ret.setAppId(tenantConfigDO.getAppId());
            ret.setSecret(tenantConfigDO.getAppSecret());
            ret.setAdapayAppId(tenantConfigDO.getAdapayAppId());
            ret.setAdapayApiKey(tenantConfigDO.getAdapayApiKey());
            ret.setAdapayRsaKey(tenantConfigDO.getAdapayRsaKey());
            ret.setSpiltOrderType(tenantConfigDO.getSpiltOrderType());
        }
        fillWxNotifyContent(id,ret);

        return success(ret);
    }

    private void fillWxNotifyContent(Long tenantId,TenantRespVO ret) {
        //1:预定成功提醒，2：剩余15分钟提醒，3：订单结束提醒
        WxNotifyConfigDO reservationNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId, tenantId)
                .eq(WxNotifyConfigDO::getType, 1)
        );

        if (reservationNotify != null) {
            ret.setReservationNotifyTempId(reservationNotify.getTemplateId());
            ret.setReservationNotifyContent(reservationNotify.getContent());
        }

        WxNotifyConfigDO orderNearlyNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId, tenantId)
                .eq(WxNotifyConfigDO::getType, 2)
        );
        if (orderNearlyNotify != null) {
            ret.setOrderNearlyOverNotifyTempId(orderNearlyNotify.getTemplateId());
            ret.setOrderNearlyOverNotifyContent(orderNearlyNotify.getContent());
        }

        WxNotifyConfigDO orderOverNotify = wxNotifyConfigMapper.selectOne(new LambdaQueryWrapper<WxNotifyConfigDO>()
                .eq(WxNotifyConfigDO::getTenantId, tenantId)
                .eq(WxNotifyConfigDO::getType, 3)
        );

        if (orderOverNotify != null) {
            ret.setOrderOverNotifyTempId(orderOverNotify.getTemplateId());
            ret.setOrderOverNotifyContent(orderOverNotify.getContent());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "获得商户分页")
//    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<PageResult<TenantRespVO>> getTenantPage(@RequestHeader(HeaderConstant.X_USER_ID) String userId,
                                                                @RequestHeader(HeaderConstant.X_TENANT_ID) Long tenantId,
                                                                @Valid TenantPageReqVO pageVO) {
        log.info("getTenantPage {} {} {}", userId, tenantId, pageVO);
        PageResult<TenantDO> pageResult = tenantService.getTenantPage(pageVO, tenantId);
        return success(TenantConvert.INSTANCE.convertPage(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商户 Excel")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    @OperateLog(type = EXPORT)
    public void exportTenantExcel(@Valid TenantExportReqVO exportReqVO,
                                  HttpServletResponse response) throws IOException {
        List<TenantDO> list = tenantService.getTenantList(exportReqVO);
        // 导出 Excel
        List<TenantExcelVO> datas = TenantConvert.INSTANCE.convertList02(list);
        ExcelUtils.write(response, "商户.xls", "数据", TenantExcelVO.class, datas);
    }


}
