package com.gec.anan.payment.service;

import com.gec.anan.model.form.payment.PaymentInfoForm;
import com.gec.anan.model.vo.payment.WxPrepayVo;
import jakarta.servlet.http.HttpServletRequest;

public interface WxPayService {


    WxPrepayVo createJsapi(PaymentInfoForm paymentInfoForm);

    void wxnotify(HttpServletRequest request);

    Boolean queryPayStatus(String orderNo);

    void handleOrder(String orderNo);

}
