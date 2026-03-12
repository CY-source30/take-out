package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {
    PageResult getDishPage(DishPageQueryDTO dishPageQueryDTO);

    List<Dish> getDishByCategoryId(long id);

    DishVO getDishById(long id);

    void updateDish(DishDTO dishDTO);

    void updateDishStatus(long id, Integer status);

    void deleteDishById(List<Long> ids);

    void addDish(DishDTO dishDTO);

    // 小程序端根据id查找菜品列表
    List<DishVO> getDishListByCategoryId(Dish dish);
}
