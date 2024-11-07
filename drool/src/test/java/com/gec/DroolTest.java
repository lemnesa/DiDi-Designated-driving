package com.gec;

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
        //1.创建会话
        KieSession kieSession = kieContainer.newKieSession();
        //2.业务逻辑，fact对象
        Order order = new Order();
        order.setAmout(90);
        kieSession.insert(order);


        //3.匹配规则
        kieSession.fireAllRules();

        //4.关闭session
        kieSession.dispose();
        System.out.println("调用成功");
    }
}
