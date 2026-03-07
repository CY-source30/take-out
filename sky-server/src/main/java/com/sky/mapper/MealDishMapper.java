package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MealDishMapper {
    void addMealDish(List<SetmealDish> setmealDishes);

    List<SetmealDish> getMealDishes(Long id);

    Long deleteSetMealById(List<Long> ids);
}
