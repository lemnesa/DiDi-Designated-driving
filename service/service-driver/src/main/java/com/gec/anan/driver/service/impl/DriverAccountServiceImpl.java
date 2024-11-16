package com.gec.anan.driver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gec.anan.driver.mapper.DriverAccountDetailMapper;
import com.gec.anan.driver.mapper.DriverAccountMapper;
import com.gec.anan.driver.service.DriverAccountService;
import com.gec.anan.model.entity.driver.DriverAccount;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gec.anan.model.entity.driver.DriverAccountDetail;
import com.gec.anan.model.form.driver.TransferForm;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class DriverAccountServiceImpl extends ServiceImpl<DriverAccountMapper, DriverAccount> implements DriverAccountService {

    @Autowired
    private DriverAccountDetailMapper driverAccountDetailMapper;



    @Override
    public Boolean transfer(TransferForm transferForm) {
        //1.去重
        LambdaQueryWrapper<DriverAccountDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DriverAccountDetail::getTradeNo, transferForm.getTradeNo());
        Long count = driverAccountDetailMapper.selectCount(queryWrapper);
        if(count>0){
            return true;
        }
        //2.发送奖励
        driverAccountDetailMapper.add(transferForm.getDriverId(),transferForm.getAmount());

        //3.添加交易记录
        DriverAccountDetail driverAccountDetail = new DriverAccountDetail();
        BeanUtils.copyProperties(transferForm, driverAccountDetail);

        return true;
    }
}
