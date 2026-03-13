package com.lj.iot.module.system.service.component;

import com.alibaba.fastjson.JSONObject;
import com.lj.iot.framework.common.pojo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;

/**
 * @author ykl
 * @since 2023/10/31
 */
@Component
@Slf4j
public class HotelBizComponent{

    @Value("${lj.hotelBizSvcUrl}")
    private String hotelSysSvcUrl;

    public boolean deleteTenant(Long id){

        try {
            HttpHeaders headers = new HttpHeaders();
            String url = String.format("%s/api/open/system/deleteTenantId?tenantId=%d",hotelSysSvcUrl,id);
            ResponseEntity<String> response = RestClient.getClient().exchange(url, HttpMethod.GET, new HttpEntity<String>(headers), String.class);
            if(response.getStatusCode() != HttpStatus.OK){
                log.error("deleteTenant error...response={}",response);
                return false;
            }
            log.info("deleteTenant response = {}",response.getBody());
            int code = JSONObject.parseObject(response.getBody()).getIntValue("code");
            if(code != 0){
                return false;
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            log.error("deleteTenant error....");
            e.printStackTrace();
        }
        return false;
    }

    public CommonResult deleteUser(String id){
        try {
            HttpHeaders headers = new HttpHeaders();
            String url = String.format("%s/api/open/system/deleteUser?userId=%s",hotelSysSvcUrl,id);
            ResponseEntity<String> response = RestClient.getClient().exchange(url, HttpMethod.GET, new HttpEntity<String>(headers), String.class);
            if(response.getStatusCode() != HttpStatus.OK){
                log.error("deleteUser error...response={}",response);
                return CommonResult.error(-1,"删除酒店用户失败!");
            }
            log.info("deleteUser response = {}",response.getBody());
            int code = JSONObject.parseObject(response.getBody()).getIntValue("code");
            if(code != 0){
                return CommonResult.error(code,JSONObject.parseObject(response.getBody()).getString("msg"));
            }
            return CommonResult.success(true);
        }catch (Exception e){
            e.printStackTrace();
            log.error("deleteUser error....");
            e.printStackTrace();
        }
        return CommonResult.error(500,"删除酒店用户异常");
    }

    public CommonResult updatePassword(String userId,String newPassword){
        try {
            HttpHeaders headers = new HttpHeaders();
            String url = String.format("%s/api/open/system/updatePassword?userId=%s&newPassword=%s",hotelSysSvcUrl,userId,newPassword);
            ResponseEntity<String> response = RestClient.getClient().exchange(url, HttpMethod.GET, new HttpEntity<String>(headers), String.class);
            if(response.getStatusCode() != HttpStatus.OK){
                log.error("updatePassword error...response={}",response);
                return CommonResult.error(-1,"更新用户密码失败!");
            }
            log.info("updatePassword response = {}",response.getBody());
            int code = JSONObject.parseObject(response.getBody()).getIntValue("code");
            if(code != 0){
                return CommonResult.error(code,JSONObject.parseObject(response.getBody()).getString("msg"));
            }
            return CommonResult.success(true);
        }catch (Exception e){
            e.printStackTrace();
            log.error("updatePassword error....");
            e.printStackTrace();
        }
        return CommonResult.error(500,"更新用户密码异常");
    }

}
