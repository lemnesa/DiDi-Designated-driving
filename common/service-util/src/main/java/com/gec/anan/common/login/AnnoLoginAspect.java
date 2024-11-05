package com.gec.anan.common.login;


import com.gec.anan.common.constant.RedisConstant;
import com.gec.anan.common.execption.AnanException;
import com.gec.anan.common.result.ResultCodeEnum;
import com.gec.anan.common.util.AuthContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@Aspect
public class AnnoLoginAspect {
    @Autowired
    private RedisTemplate redisTemplate;
    //环绕通知
    //@Around("execution(* com.gec.anan.*.controller.*.*(..)) && @annotation(AnnoLogin)")//切点表达式
    //增强类
    public Object login(ProceedingJoinPoint proceedingJoinPoint,AnnoLogin annoLogin) throws Throwable {
        //1获取token
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes attributes  = (ServletRequestAttributes) requestAttributes;
        String token = attributes.getRequest().getHeader("token");
        //2判断token是否为空
        //null则提示未登录
        if(StringUtils.isEmpty(token)){
            throw new AnanException(ResultCodeEnum.LOGIN_AUTH );
        }

        //3有token则查询redis的customerId
        String customerId = (String) redisTemplate.opsForValue().get(RedisConstant.USER_LOGIN_KEY_PREFIX + token);
        //4存入到threadlocal中，（每个线程的副本信息）
        if(StringUtils.hasText(customerId)){
            AuthContextHolder.setUserId(Long.parseLong(customerId));
        }
        return proceedingJoinPoint.proceed();
    }
}
