package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("userDishController")
@Slf4j
@RequestMapping("/user/dish")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    @GetMapping("/list")
    public Result<List<DishVO>> getDishListByCategoryId (Long categoryId) {
        log.info("根据分类id{}查询的菜品",categoryId);
        
        String key = "dish_" + categoryId;
        
        // 先从redis里面查询是否存在缓存
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);

        // 如果存在缓存 直接返回
        if (list != null && list.size() > 0){
            return Result.success(list);
        }

        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();

        // 如果不存在需要查询数据库
        List<DishVO> dishList = dishService.getDishListByCategoryId(dish);

        // 然后将查询的数据 缓存到redis里面
        redisTemplate.opsForValue().set(key,dishList);
        return Result.success(dishList);
    }
}
