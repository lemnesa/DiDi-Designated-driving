package com.gec.anan.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gec.anan.model.entity.order.OrderInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.form.order.StartDriveForm;
import com.gec.anan.model.form.order.UpdateOrderBillForm;
import com.gec.anan.model.form.order.UpdateOrderCartForm;
import com.gec.anan.model.vo.base.PageVo;
import com.gec.anan.model.vo.order.*;

import java.math.BigDecimal;

public interface OrderInfoService extends IService<OrderInfo> {

    Boolean updateOrderCart(UpdateOrderCartForm updateOrderCartForm);

    Boolean driverArriveStartLocation(Long orderId, Long driverId);

    CurrentOrderInfoVo searchCustomerCurrentOrder(Long customerId);

    //返回订单记录的主键id
    Long saveOrderInfo(OrderInfoForm orderInfoForm);

    Integer getOrderStatus(Long orderId);

    Boolean robNewOrder(Long driverId, Long orderId);

    Boolean startDrive(StartDriveForm startDriveForm);

    CurrentOrderInfoVo searchDriverCurrentOrder(Long driverId);

    Long getOrderNumByTime(String startTime, String endTime);

    Boolean endDrive(UpdateOrderBillForm updateOrderBillForm);

    PageVo findCustomerOrderPage(Page<OrderInfo> pageVoPage, Long customerId);

    PageVo findDriverOrderPage(Page<OrderInfo> pageParam, Long driverId);

    Boolean updateCouponAmount(Long orderId, BigDecimal couponAmount);

    OrderBillVo getOrderBillInfo(Long orderId);

    OrderProfitsharingVo getOrderProfitsharing(Long orderId);

    Boolean sendOrderBillInfo(Long orderId, Long driverId);

    OrderPayVo getOrderPayVo(String orderNo, Long customerId);

    Boolean updateOrderPayStatus(String orderNo);

    OrderRewardVo getOrderRewardFee(String orderNo);

    void orderCancel(Long orderId);
}
