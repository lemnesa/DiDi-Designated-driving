package com.gec.anan.customer.service.impl;

import com.alibaba.fastjson.JSON;
import com.gec.anan.common.result.Result;
import com.gec.anan.customer.service.OrderService;
import com.gec.anan.map.client.MapFeignClient;
import com.gec.anan.model.form.customer.ExpectOrderForm;
import com.gec.anan.model.form.customer.SubmitOrderForm;
import com.gec.anan.model.form.map.CalculateDrivingLineForm;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.form.rules.FeeRuleRequestForm;
import com.gec.anan.model.vo.customer.ExpectOrderVo;
import com.gec.anan.model.vo.map.DrivingLineVo;
import com.gec.anan.model.vo.rules.FeeRuleResponseVo;
import com.gec.anan.order.client.OrderInfoFeignClient;
import com.gec.anan.rules.client.FeeRuleFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class OrderServiceImpl implements OrderService {
    @Autowired
    private MapFeignClient mapFeignClient;
    @Autowired
    private OrderInfoFeignClient orderInfoFeignClient;

    @Autowired
    private FeeRuleFeignClient feeRuleFeignClient;


    //预估费用
    @Override
    public ExpectOrderVo expectOrder(ExpectOrderForm expectOrderForm) {
        //1.预估驾驶路线
        CalculateDrivingLineForm calculateDrivingLineForm = new CalculateDrivingLineForm();
        BeanUtils.copyProperties(expectOrderForm, calculateDrivingLineForm);
        Result<DrivingLineVo> drivingLineVoResult = mapFeignClient.calculateDrivingLine(calculateDrivingLineForm);
        DrivingLineVo drivingLineVo = drivingLineVoResult.getData();

        //2.预估费用
        FeeRuleRequestForm feeRuleRequestForm = new FeeRuleRequestForm();
        feeRuleRequestForm.setStartTime(new Date());
        feeRuleRequestForm.setWaitMinute(0);
        feeRuleRequestForm.setDistance(drivingLineVo.getDistance());
        Result<FeeRuleResponseVo> feeRuleResponseVoResult = feeRuleFeignClient.calculateOrderFee(feeRuleRequestForm);
        FeeRuleResponseVo feeRuleResponseVo = feeRuleResponseVoResult.getData();

        System.out.println("返回的预估费用:"+ JSON.toJSONString(feeRuleResponseVo));


        //3.返回vo对象
        ExpectOrderVo expectOrderVo = new ExpectOrderVo();
        expectOrderVo.setDrivingLineVo(drivingLineVo);
        expectOrderVo.setFeeRuleResponseVo(feeRuleResponseVo);
        return expectOrderVo;
    }

    //乘客下单的业务逻辑
    @Override
    public Long submitOrder(SubmitOrderForm submitOrderForm) {
        //1.重新计算路线
        CalculateDrivingLineForm calculateDrivingLineForm = new CalculateDrivingLineForm();
        BeanUtils.copyProperties(submitOrderForm, calculateDrivingLineForm);
        Result<DrivingLineVo> drivingLineVoResult = mapFeignClient.calculateDrivingLine(calculateDrivingLineForm);
        //返回第一条线路
        DrivingLineVo drivingLineVo = drivingLineVoResult.getData();

        //2.重新计算价格
        FeeRuleRequestForm feeRuleRequestForm = new FeeRuleRequestForm();
        feeRuleRequestForm.setDistance(drivingLineVo.getDistance());
        feeRuleRequestForm.setWaitMinute(0);
        feeRuleRequestForm.setStartTime(new Date());

        Result<FeeRuleResponseVo> feeRuleResponseVoResult = feeRuleFeignClient.calculateOrderFee(feeRuleRequestForm);
        FeeRuleResponseVo feeRuleResponseVo = feeRuleResponseVoResult.getData();


        //3.封装信息，远程调用
        OrderInfoForm orderInfoForm = new OrderInfoForm();
        BeanUtils.copyProperties(drivingLineVo, orderInfoForm);
        orderInfoForm.setExpectDistance(drivingLineVo.getDistance());
        orderInfoForm.setExpectAmount(feeRuleResponseVo.getTotalAmount());
        Result<Long> longResult = orderInfoFeignClient.saveOrderInfo(orderInfoForm);
        Long orderId = longResult.getData();

        //4.TODO 司机抢单

        //5.返回订单的id
        return orderId;
    }

    @Override
    public Integer getOrderStatus(Long orderId) {
        return null;
    }

}
