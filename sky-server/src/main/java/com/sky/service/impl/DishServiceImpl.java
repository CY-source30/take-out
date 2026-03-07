package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorsMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorsMapper dishFlavorsMapper;

    // 分页查询菜品
    @Override
    public PageResult getDishPage(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        List<DishVO> dish = dishMapper.getDishPage(dishPageQueryDTO);
        Page p = (Page) dish;
        long total = p.getTotal();
        List result = p.getResult();
        PageResult pr = new PageResult(total, result);
        return pr;
    }

    // 根据分类id查询菜品
    @Override
    public List<Dish> getDishByCategoryId(long categoryId) {
        log.info("根据分类id查询菜品:{}",categoryId);
        return dishMapper.getDishByCategoryId(categoryId);
    }

    // 根据菜品id进行查询(数据回显)
    @Override
    @Transactional(rollbackFor =  Exception.class)
    public DishVO getDishById(long id) {
        log.info("根据菜品ID查询");
        // 先对菜品和口味 进行连表查询 获得这个菜品的口味集合
        List<DishFlavor> flavors = dishMapper.getDishFavoursById(id);
        // 再对菜品以及分类进行连表查询 最重要的是同时获得这个菜品的分类姓名
        DishVO dishVO = dishMapper.getDishCategoryById(id);
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    // 修改菜品信息
    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void updateDish(DishDTO dishDTO) {
        log.info("修改的具体信息情况为{}",dishDTO);
        // 首先第一步 需要把数据库中的口味给删除 然后再添加新的口味
        dishFlavorsMapper.deleteDishFlavors(Arrays.asList(dishDTO.getId()));
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if ( flavors != null && ! flavors.isEmpty()) {
            flavors.forEach(flavor -> {
                flavor.setDishId(dishDTO.getId());
            });
            dishFlavorsMapper.insertDishFlavors(flavors);
        }
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.updateDish(dish);
    }

    // 修改菜品起售状态
    @Override
    public void updateDishStatus(long id, Integer status) {
        Dish dish = Dish.builder()
                .status(status)
                .id(id)
                .build();
        dishMapper.updateDish(dish);
    }

    // 批量删除菜品
    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void deleteDishById(List<Long> ids) {
        // 如果菜品在售中就不能删除
        long countOnSale = dishMapper.getDishStatus(ids);
        if (countOnSale > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
        }
        // 如果菜品关联了套餐就不能删除
        long countInSetMeal = dishMapper.getDishOfSetMeal(ids);
        if (countInSetMeal > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        // 删除菜品的同时 对应的flavors也需要删除
        dishFlavorsMapper.deleteDishFlavors(ids);
        dishMapper.deleteDishById(ids);
    }

    // 新增菜品
    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void addDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        // 新增菜品
        dishMapper.addDish(dish);


        List<DishFlavor> flavors = dishDTO.getFlavors();
        flavors.forEach(flavor -> {
            flavor.setDishId(dish.getId());
        });
        // 新增菜品的口味
        dishFlavorsMapper.insertDishFlavors(flavors);


    }
}
