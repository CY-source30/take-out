package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.JwtClaimsConstant;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.JwtProperties;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.utils.JwtUtil;
import com.sky.vo.UserLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper userMapper;

    private static final String url = "https://api.weixin.qq.com/sns/jscode2session";

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UserLoginVO wechatLogin(UserLoginDTO userLoginDTO) {
        // 首先是给微信发送请求
        String openid = getOpenid(userLoginDTO);

        if (openid == null) {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        User user = userMapper.getUserByOpenid(openid);


        // 如果数据库中没有该用户 则插入数据库
        if (user == null) {
            // 然后再查询数据库中是否有该用户 如果没有则自动注册 插入数据库
            user = User.builder().
                    openid(openid).
                    createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }

        // 接着生成jwt令牌
        Map<String, Object> map = new HashMap<>();
        map.put(JwtClaimsConstant.USER_ID,user.getId());
        log.info("用户登录前,用户id为:{}",user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), map);
        log.info("用户登录的token为:{}", token);
        // 最后封装结果
        return UserLoginVO.builder().openid(openid)
                .token(token)
                .id(user.getId())
                .build();
    }

    private String getOpenid(UserLoginDTO userLoginDTO) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("appid",weChatProperties.getAppid());
        paramMap.put("secret",weChatProperties.getSecret());
        paramMap.put("js_code", userLoginDTO.getCode());
        paramMap.put("grant_type","authorization_code");
        String json = HttpClientUtil.doGet(url, paramMap);

        // 将json字符串转换为对象
        JSONObject jsonObject = JSON.parseObject(json);
        return jsonObject.get("openid").toString();
    }
}
