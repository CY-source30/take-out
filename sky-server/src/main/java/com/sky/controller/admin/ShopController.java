package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
@Api("店铺相关接口")
public class ShopController {
    @Autowired
    private RedisTemplate redisTemplate;

    private static final String Key = "ShopStatus";

    @ApiOperation("设置店铺状态接口")
    @PutMapping("/{status}")
    public Result setShopStatus(@PathVariable Integer status){
        redisTemplate.opsForValue().set(Key,status);
        log.info("设置店铺的状态为：{}",status == 1 ? "营业中" : "打烊中");
        return Result.success();
    }

    @ApiOperation("获取营业状态接口")
    @GetMapping("/status")
    public Result<Integer> getShopStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(Key);
        return Result.success(status);
    }
}
