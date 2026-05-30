package com.sky.mapper;

import com.sky.anno.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SetMealMapper {
    List<SetmealVO> getSetMealList(SetmealPageQueryDTO setmealPageQueryDTO);

    @AutoFill(value = OperationType.INSERT)
    Long addSetMeal(Setmeal setmeal);

    SetmealVO getSetMealById(Long id);

    void deleteSetMealById(List<Long> ids);

    @AutoFill(value = OperationType.UPDATE)
    void updateSetMeal(Setmeal setmeal);

    Integer getDishStopCount(Long id);

    long getSetMealOnSale(List<Long> ids);

    List<Setmeal> list(Setmeal setmeal);

    List<DishItemVO> getDishItemById(Long id);

    Integer countByStatus(@Param("status") Integer status);
}
