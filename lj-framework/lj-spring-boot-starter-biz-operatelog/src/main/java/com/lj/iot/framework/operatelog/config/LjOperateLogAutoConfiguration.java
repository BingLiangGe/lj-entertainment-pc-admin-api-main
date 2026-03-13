package com.lj.iot.framework.operatelog.config;

import com.lj.iot.framework.operatelog.core.aop.OperateLogAspect;
import com.lj.iot.framework.operatelog.core.service.OperateLogFrameworkService;
import com.lj.iot.framework.operatelog.core.service.OperateLogFrameworkServiceImpl;
import com.lj.iot.module.system.api.logger.OperateLogApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class LjOperateLogAutoConfiguration {

    @Bean
    public OperateLogAspect operateLogAspect() {
        return new OperateLogAspect();
    }

    @Bean
    public OperateLogFrameworkService operateLogFrameworkService(OperateLogApi operateLogApi) {
        return new OperateLogFrameworkServiceImpl(operateLogApi);
    }

}
