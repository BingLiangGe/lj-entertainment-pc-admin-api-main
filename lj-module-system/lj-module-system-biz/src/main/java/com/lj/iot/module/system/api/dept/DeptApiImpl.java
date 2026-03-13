package com.lj.iot.module.system.api.dept;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.api.dept.dto.DeptRespDTO;
import com.lj.iot.module.system.convert.dept.DeptConvert;
import com.lj.iot.module.system.dal.dataobject.dept.DeptDO;
import com.lj.iot.module.system.service.dept.DeptService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.List;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

/**
 *  提供 RESTful API 接口，给 Feign 调用
 */
@RestController
@Validated
public class DeptApiImpl implements DeptApi {

    @Resource
    private DeptService deptService;

    @Override
    public CommonResult<DeptRespDTO> getDept(Long id) {
        DeptDO dept = deptService.getDept(id);
        return success(DeptConvert.INSTANCE.convert03(dept));
    }

    @Override
    public CommonResult<List<DeptRespDTO>> getDeptList(Collection<Long> ids) {
        List<DeptDO> depts = deptService.getDeptList(ids);
        return success(DeptConvert.INSTANCE.convertList03(depts));
    }

    @Override
    public CommonResult<Boolean> validateDeptList(Collection<Long> ids) {
        deptService.validateDeptList(ids);
        return success(true);
    }

}
