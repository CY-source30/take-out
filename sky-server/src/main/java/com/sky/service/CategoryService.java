package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;

import java.util.List;

public interface CategoryService {
    // 分类的分页查询
    PageResult getCategoryPage(CategoryPageQueryDTO categoryPageQueryDTO);

    // 新增分类
    void addCategory(CategoryDTO categoryDTO);

    // 启用禁用分类
    void updateCategoryStatus(Integer status, Long id);

    // 更改分类
    void updateCategory(CategoryDTO categoryDTO);

    // 删除分类
    void deleteCategory(Integer id);

    // 根据类型 查询
    List<Category> getCategoryList(Integer type);
}
