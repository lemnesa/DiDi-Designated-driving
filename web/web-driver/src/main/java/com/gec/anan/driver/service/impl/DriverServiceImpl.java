package com.gec.anan.driver.service.impl;

import com.gec.anan.common.constant.RedisConstant;
import com.gec.anan.common.execption.AnanException;
import com.gec.anan.common.result.Result;
import com.gec.anan.common.result.ResultCodeEnum;
import com.gec.anan.driver.client.DriverInfoFeignClient;
import com.gec.anan.driver.service.DriverService;
import com.gec.anan.model.entity.driver.DriverSet;
import com.gec.anan.model.form.driver.DriverFaceModelForm;
import com.gec.anan.model.form.driver.UpdateDriverAuthInfoForm;
import com.gec.anan.model.vo.driver.DriverAuthInfoVo;
import com.gec.anan.model.vo.driver.DriverLoginVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class DriverServiceImpl implements DriverService {

    @Autowired
    private DriverInfoFeignClient client;
    @Autowired
    private RedisTemplate redisTemplate;
    @Override
    public String login(String code) {
//        Result<Long> login = client.Login(code);
//        Long driverId = login.getData();
//        String token = UUID.randomUUID().toString().replace("-", "");
//        redisTemplate.opsForValue().set(token, driverId);
//        return token;


        //1.远程调用返回{code,data：{driverId},message}
        Result<Long> login = client.Login(code);
        //处理调用失败产生的异常
        if(login.getCode()!=200){
            throw new AnanException(login.getCode(),login.getMessage() );
        }
        Long driverId = login.getData();
        //处理远程调用的错误
        if(driverId==null){
            throw  new AnanException(ResultCodeEnum.DATA_ERROR);
        }
        //2.生成token
        String token = UUID.randomUUID().toString().replaceAll("-","");
        //3.将生成的token设置到redis中
        redisTemplate.opsForValue().set(RedisConstant.USER_LOGIN_KEY_PREFIX+token, driverId.toString(),
                RedisConstant.USER_LOGIN_KEY_TIMEOUT, TimeUnit.SECONDS);

        return token;
    }


    //获取司机登录信息
    @Override
    public DriverLoginVo getDriverLoginInfo(Long driverId) {
//        return client.getDriverLoginInfo(driverId).getData();

        Result<DriverLoginVo> driverLoginInfo = client.getDriverLoginInfo(driverId);
        if(driverLoginInfo==null){
            throw new AnanException(driverLoginInfo.getCode(), driverLoginInfo.getMessage());
        }
        DriverLoginVo driverLoginVo = driverLoginInfo.getData();
        if(driverLoginVo==null){
            throw new AnanException(ResultCodeEnum.DATA_ERROR);
        }
        return driverLoginVo;
    }

    //获取司机的认证信息
    @Override
    public DriverAuthInfoVo getDriverAuthInfo(Long driverId) {
        Result<DriverAuthInfoVo> driverAuthInfo = client.getDriverAuthInfo(driverId);
        if(driverAuthInfo==null){
            throw new AnanException(driverAuthInfo.getCode(), driverAuthInfo.getMessage());
        }
//        if(driverAuthInfo.getData()){
//            throw new AnanException(ResultCodeEnum.)
//        }
        return driverAuthInfo.getData();
    }

    //更新司机的认证信息
    @Override
    public Boolean updateDriverAuthInfo(UpdateDriverAuthInfoForm updateDriverAuthInfoForm) {
        return client.UpdateDriverAuthInfo(updateDriverAuthInfoForm).getData();
    }

    //创建司机人脸模型
    @Override
    public Boolean creatDriverFaceModel(DriverFaceModelForm driverFaceModelForm) {
        Result<Boolean> booleanResult = client.creatDriverFaceModel(driverFaceModelForm);
        return booleanResult.getData();
    }


}
