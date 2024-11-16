package com.gec.anan.rules.service.impl;

import com.gec.anan.model.form.rules.ProfitsharingRuleRequest;
import com.gec.anan.model.form.rules.ProfitsharingRuleRequestForm;
import com.gec.anan.model.vo.rules.ProfitsharingRuleResponse;
import com.gec.anan.model.vo.rules.ProfitsharingRuleResponseVo;
import com.gec.anan.rules.mapper.ProfitsharingRuleMapper;
import com.gec.anan.rules.service.ProfitsharingRuleService;
import com.gec.anan.rules.util.DroolsHelper;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class ProfitsharingRuleServiceImpl implements ProfitsharingRuleService {

    @Autowired
    private ProfitsharingRuleMapper rewardRuleMapper;

    private static final String RULES_CUSTOMER_RULES_DRL = "rules/ProfitsharingRule.drl";

    //
    @Override
    public ProfitsharingRuleResponseVo calculateOrderProfitsharingFee(ProfitsharingRuleRequestForm profitsharingRuleRequestForm) {
        //设置请求对象
        ProfitsharingRuleRequest profitsharingRuleRequest = new ProfitsharingRuleRequest();
        profitsharingRuleRequest.setOrderNum(profitsharingRuleRequestForm.getOrderNum());
        profitsharingRuleRequest.setOrderAmount(profitsharingRuleRequestForm.getOrderAmount());

        KieSession kieSession = DroolsHelper.loadForRule(RULES_CUSTOMER_RULES_DRL);
        //封装返回对象

        ProfitsharingRuleResponse profitsharingRuleResponse = new ProfitsharingRuleResponse();
        kieSession.setGlobal("profitsharingRuleResponse",profitsharingRuleResponse);

        kieSession.insert(profitsharingRuleResponse);
        kieSession.fireAllRules();
        kieSession.dispose();

        //返回vo对象
        ProfitsharingRuleResponseVo profitsharingRuleResponseVo = new ProfitsharingRuleResponseVo();
        BeanUtils.copyProperties(profitsharingRuleResponse,profitsharingRuleResponseVo);
        return profitsharingRuleResponseVo;
    }
}
