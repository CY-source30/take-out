package com.sky.enumeration;

/**
 * 数据库操作类型
 * 使用这种枚举类的好处 就是避免 写字符串 大小写或者拼写导致错误
 */
public enum OperationType {

    /**
     * 更新操作
     */
    UPDATE,

    /**
     * 插入操作
     */
    INSERT

}
