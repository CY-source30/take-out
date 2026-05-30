package com.sky.mapper;

import com.sky.dto.UserCountDTO;
import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {

    @Select("select * from user where openid = #{openid}")
    User getUserByOpenid(String openid);

    @Select("select * from user where id = #{id}")
    User getUserById(Long id);

    // 新插入用户
    void insert(User user);

    List<UserCountDTO> getNewUserCountBatch(LocalDate begin, LocalDate end);

    Integer getUserCountBefore(LocalDate begin);

    Integer countByTime(@Param("beginTime") LocalDateTime beginTime,
                        @Param("endTime") LocalDateTime endTime);
}
