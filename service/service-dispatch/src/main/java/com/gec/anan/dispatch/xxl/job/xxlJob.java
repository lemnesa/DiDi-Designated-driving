package com.gec.anan.dispatch.xxl.job;

import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;

@Component
public class xxlJob {
    @XxlJob("firstJobHandler")
    public void fun(){
        System.out.println("自定义集成的方法");
    }
}
