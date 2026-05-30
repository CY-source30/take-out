package com.sky.anno;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    // 这里本质上 是注解的属性值 因为这里是自定义注解
    // 所以必须使用 value() 这种语法形式
    // 而这里的OperationType 是我自己定义的一个枚举类
    // 这样一来 在使用这个注解的时候 就必须传入 value值
    // 而value值 只能是我枚举里面的常量
    OperationType value();
}
