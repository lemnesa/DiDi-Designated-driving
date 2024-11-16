package com.gec.anan.dispatch.xxl.job;

import com.xxl.job.core.handler.annotation.XxlJob;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.stereotype.Component;

@Schema(description = "定时任务的方法实现")
@Component
public class xxlJob {

    @XxlJob("firstJobHandler")
    public void fun(){
        System.out.println("自定义集成的方法");
    }
}
