package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.SetMealEnableFailedException;
import com.sky.mapper.MealDishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetMealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class SetMealServiceImpl implements SetMealService {
    @Autowired
    private SetMealMapper setMealMapper;

    @Autowired
    private MealDishMapper mealDishMapper;

    @Override
    public PageResult getSetMealList(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());

        List<SetmealVO> list = setMealMapper.getSetMealList(setmealPageQueryDTO);
        Page p = (Page) list;
        List records = p.getResult();
        long total = p.getTotal();
        return new PageResult(total, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSetMeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        // 新添加套餐
        setMealMapper.addSetMeal(setmeal);
        Long id = setmeal.getId();

        // 将套餐里面的菜品添加套餐id
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> {
            setmealDish.setSetmealId(id);
        });

        // 再将套餐里面的菜品添加到表中
        mealDishMapper.addMealDish(setmealDishes);
    }

    @Override
    public SetmealVO getSetMealById(Long id) {
        // 先联表查询其他两个 对于数组（列表）
        SetmealVO setmealVO = setMealMapper.getSetMealById(id);

        // 单独查询套餐里面的菜品列表
        List<SetmealDish> setmealDishList = mealDishMapper.getMealDishes(id);
        if (setmealVO != null) {
            setmealVO.setSetmealDishes(setmealDishList);
            return setmealVO;
        }
        throw new RuntimeException(MessageConstant.UNKNOWN_ERROR);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSetMealById(List<Long> ids) {
        // 起售中的套餐不能删除
        long count = setMealMapper.getSetMealOnSale(ids);
        if (count > 0) {
            throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
        }
        // 删除套餐表
        setMealMapper.deleteSetMealById(ids);
        // 删除套餐表里面的菜品
        mealDishMapper.deleteSetMealById(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSetMeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        // 更新菜品套餐信息
        setMealMapper.updateSetMeal(setmeal);

        // 删除原有的套餐内菜品
        Long count = mealDishMapper.deleteSetMealById(Arrays.asList(setmeal.getId()));
        if (count != 0) {
            mealDishMapper.addMealDish(setmealDTO.getSetmealDishes());
        }
    }

    @Override
    public void updateSetMealStatus(Integer status, Long id) {
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status).build();

        // 先查询该套餐里面菜品的停售菜品的个数
        Integer count = setMealMapper.getDishStopCount(id);
        if (count != 0) {
            throw new SetMealEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
        }

        // 更新套餐的起售状态
        setMealMapper.updateSetMeal(setmeal);
    }

    @Override
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> list = setMealMapper.list(setmeal);
        return list;
    }

    @Override
    public List<DishItemVO> getDishItemById(Long id) {
        return setMealMapper.getDishItemById(id);
    }
}
