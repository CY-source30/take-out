package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetMealService {
    PageResult getSetMealList(SetmealPageQueryDTO setmealPageQueryDTO);

    void addSetMeal(SetmealDTO setmealDTO);

    SetmealVO getSetMealById(Long id);

    void deleteSetMealById(List<Long> ids);

    void updateSetMeal(SetmealDTO setmealDTO);

    void updateSetMealStatus(Integer status, Long id);

    List<Setmeal> list(Setmeal setmeal);

    List<DishItemVO> getDishItemById(Long id);
}
