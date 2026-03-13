package com.lj.iot.module.system.api.dept;

import com.lj.iot.framework.common.pojo.CommonResult;
import com.lj.iot.module.system.service.dept.PostService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collection;

import static com.lj.iot.framework.common.pojo.CommonResult.success;

/**
 * 提供 RESTful API 接口，给 Feign 调用
 * @author geliangbin
 */
@RestController
@Validated
public class PostApiImpl implements PostApi {

    @Resource
    private PostService postService;

    @Override
    public CommonResult<Boolean> validPostList(Collection<Long> ids) {
        postService.validatePostList(ids);
        return success(true);
    }

}
