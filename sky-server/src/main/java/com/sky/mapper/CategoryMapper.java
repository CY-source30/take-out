package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.AutoFill;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CategoryMapper {
    // 分页查询
    Page<Category> getCategoryPage(CategoryPageQueryDTO categoryPageQueryDTO);

    // 新增分类
    @AutoFill(value = OperationType.INSERT)
    void addCategory(Category category);

    // 更新分类
    @AutoFill(value = OperationType.UPDATE)
    void updateCategory(Category category);

    // 根据id删除分类
    @Delete("delete from category where id = #{id}")
    void deleteCategory(Integer id);

    // 根据分类类别查询
    List<Category> getCategoryList(Integer type);

    // 查询有没有关联的套餐
    Integer SetMealCountById(Integer id);

    // 查询有没有关联的菜品
    Integer DishCountById(Integer id);
}
