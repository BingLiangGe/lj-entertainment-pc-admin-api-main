package com.lj.iot.framework.common.util.object;

import com.lj.iot.framework.common.pojo.PageParam;

/**
 * {@link PageParam} 工具类
 *
 * @author geliangbin
 */
public class PageUtils {

    public static int getStart(PageParam pageParam) {
        return (pageParam.getPageNo() - 1) * pageParam.getPageSize();
    }

}
