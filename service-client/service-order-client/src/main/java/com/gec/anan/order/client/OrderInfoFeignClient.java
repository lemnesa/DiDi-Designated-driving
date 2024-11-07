package com.gec.anan.order.client;

import com.gec.anan.common.result.Result;
import com.gec.anan.model.form.customer.ExpectOrderForm;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.vo.customer.ExpectOrderVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(value = "service-order")
public interface OrderInfoFeignClient {

    @PostMapping("/order/info/expectOrder")
    public Result<ExpectOrderVo> expectOrder(@RequestBody ExpectOrderForm expectOrderForm);
    @PostMapping("/order/info/saveOrderInfo")
    public Result<Long> saveOrderInfo(@RequestBody OrderInfoForm orderInfoForm);

    @GetMapping("/order/info/getOrderStatus{orderId}")
    public Result<Integer> getOrderStatus(@PathVariable("orderId") Long orderId);
}