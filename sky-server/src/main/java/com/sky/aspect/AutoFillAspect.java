package com.sky.aspect;

import com.sky.anno.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    // 设置切入点
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.anno.AutoFill)")
    public void autoFillPointCut() {}

    // 设置前置通知
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint) {
        // 1. 先获取被拦截到的方法签名 然后需要强转成 MethodSignature 类型 以便获得其方法上的注解
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        // 2. 获得方法上的注解
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        // 3. 获得注解里面的value值 即数据库的操作类型
        OperationType type = autoFill.value();

        Object[] args = joinPoint.getArgs();  // 获取被拦截到的方法里面的所有参数
        if (args == null || args.length == 0) {
            return;
        }
        // 获得参数的实体类对象
        Object entity = args[0];

        // 数据库的insert操作 更新四个属性
        if (type == OperationType.INSERT) {
            try {
                log.info("开始设置插入时的公共字段...");
                // 4. 获得实体类对象的字节码文件 然后通过反射机制 获得所有的方法 然后指定set方法 以及set方法里面所需的参数
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);

                // 5. 调用set方法 设置属性值
                setCreateUser.invoke(entity, BaseContext.getCurrentId());
                setCreateTime.invoke(entity,LocalDateTime.now());
                setUpdateUser.invoke(entity, BaseContext.getCurrentId());
                setUpdateTime.invoke(entity,LocalDateTime.now());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if (type == OperationType.UPDATE) {
            // 数据库的update操作 更新两个属性
            try {
                log.info("开始设置更新时的公共字段...");
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                setUpdateUser.invoke(entity, BaseContext.getCurrentId());
                setUpdateTime.invoke(entity,LocalDateTime.now());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    }

}
