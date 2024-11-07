package com.gec.anan.order.controller;

import com.gec.anan.common.login.AnanLogin;
import com.gec.anan.common.result.Result;
import com.gec.anan.model.form.customer.ExpectOrderForm;
import com.gec.anan.model.form.order.OrderInfoForm;
import com.gec.anan.model.vo.customer.ExpectOrderVo;
import com.gec.anan.model.vo.order.CurrentOrderInfoVo;
import com.gec.anan.order.service.OrderInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Tag(name = "订单API接口管理")
@RestController
@RequestMapping(value="/order/info")
@SuppressWarnings({"unchecked", "rawtypes"})
public class OrderInfoController {
    @Autowired
    private OrderInfoService orderInfoService;

	
    @Operation(summary = "用户当前的订单")
    @GetMapping("/searchCustomerCurrentOrder")
    public Result<CurrentOrderInfoVo> searchCustomerCurrentOrder(){
        CurrentOrderInfoVo currentOrderInfoVo = new CurrentOrderInfoVo();
        currentOrderInfoVo.setIsHasCurrentOrder(false);
        return Result.ok(currentOrderInfoVo);
    }

//    @Operation(summary = "预估订单费用")
//    @PostMapping("/expectOrder")
//    public Result<ExpectOrderVo> expectOrder(@RequestBody ExpectOrderForm expectOrderForm){
//        return Result.ok(orderInfoService.expectOrder(expectOrderForm));
//    }

    @Operation(summary = "保存实际订单数据")
    @PostMapping("/saveOrderInfo")
    public Result<Long> saveOrderInfo(@RequestBody OrderInfoForm orderInfoForm){
        return Result.ok(orderInfoService.saveOrderInfo(orderInfoForm));
    }


    @Operation(summary = "根据订单id查询订单状态")
    @GetMapping("/getOrderStatus{orderId}")
    public Result<Integer> getOrderStatus(@PathVariable("orderId") Long orderId){
        return Result.ok(orderInfoService.getOrderStatus(orderId));
    }
}

