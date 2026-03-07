package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishMapper {
    Page<DishVO> getDishPage(DishPageQueryDTO dishPageQueryDTO);

    List<Dish> getDishByCategoryId(long categoryId);

    List<DishFlavor> getDishFavoursById(long id);

    DishVO getDishCategoryById(long id);

    @AutoFill(value = OperationType.UPDATE)
    void updateDish(Dish dish);

    void deleteDishById(List<Long> ids);

    @AutoFill(value = OperationType.INSERT)
    void addDish(Dish dish);

    long getDishStatus(List<Long> ids);

    long getDishOfSetMeal(List<Long> ids);
}
