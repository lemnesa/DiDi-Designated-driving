package com.gec;


import com.gec.pojo.Order;
import org.junit.jupiter.api.Test;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class DroolTest {
    @Autowired
    private KieContainer kieContainer;


    @Test
    public void test(){
        //开启会话对象
        KieSession kieSession = kieContainer.newKieSession();
        Order order = new Order();
        order.setAmout(800);

        kieSession.insert(order);

        kieSession.fireAllRules();

        kieSession.dispose();
        System.out.println("订单金额：" + order.getAmout() +
                "，添加积分：" + order.getScore());
    }

}
