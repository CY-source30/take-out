package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {
    Page<DishVO> getDishPage(DishPageQueryDTO dishPageQueryDTO);

    List<Dish> getDishByCategoryId(long categoryId);

    List<DishFlavor> getDishFlavorsById(List<Long> ids);

    DishVO getDishWithCategoryById(long id);

    @AutoFill(value = OperationType.UPDATE)
    void updateDish(Dish dish);

    void deleteDishById(List<Long> ids);

    @AutoFill(value = OperationType.INSERT)
    void addDish(Dish dish);

    long getDishStatus(List<Long> ids);

    long getDishOfSetMeal(List<Long> ids);

    List<Dish> getDishByCategoryWithStatusId(Dish dish);

    @Select("select category_id from dish where id = #{id}")
    Long getDishCategoryId(long id);

    Integer countByStatus(@Param("status") Integer status);
}
