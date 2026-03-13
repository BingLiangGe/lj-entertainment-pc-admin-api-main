package com.lj.iot.module.system.api.permission;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.service.permission.RoleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collection;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

@RestController 
@Validated
public class RoleApiImpl implements RoleApi {

    @Resource
    private RoleService roleService;

    @Override
    public CommonResult<Boolean> validRoleList(Collection<Long> ids) {
        roleService.validateRoleList(ids);
        return success(true);
    }
}
