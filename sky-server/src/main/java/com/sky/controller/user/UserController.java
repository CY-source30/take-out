package com.sky.controller.user;

import com.sky.dto.UserLoginDTO;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserLoginVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/user")
@Slf4j
@Api("用户相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<UserLoginVO> wechatLogin(@RequestBody UserLoginDTO userLoginDTO) {
        log.info("用户登录的微信授权码为{}",userLoginDTO.getCode());

        // 调用服务层方法，处理用户登录逻辑
        UserLoginVO userLoginVO = userService.wechatLogin(userLoginDTO);
        return Result.success(userLoginVO);
    }
}
