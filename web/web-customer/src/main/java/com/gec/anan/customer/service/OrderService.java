package com.gec.anan.customer.service;

import com.gec.anan.model.form.customer.ExpectOrderForm;
import com.gec.anan.model.form.customer.SubmitOrderForm;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.vo.customer.ExpectOrderVo;

public interface OrderService {

    ExpectOrderVo expectOrder(ExpectOrderForm expectOrderForm);

    Long submitOrder(SubmitOrderForm submitOrderForm);

    Integer getOrderStatus(Long orderId);
}
