package com.gec.anan.order.service;

import com.gec.anan.model.entity.order.OrderInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gec.anan.model.form.customer.ExpectOrderForm;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.vo.customer.ExpectOrderVo;

public interface OrderInfoService extends IService<OrderInfo> {

    ExpectOrderVo expectOrder(ExpectOrderForm expectOrderForm);

    Long saveOrderInfo(OrderInfoForm orderInfoForm);

    Integer getOrderStatus(Long orderId);

}
