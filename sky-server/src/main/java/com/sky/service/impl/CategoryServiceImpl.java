package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    // 分页查询
    @Override
    public PageResult getCategoryPage(CategoryPageQueryDTO categoryPageQueryDTO) {
        int page = categoryPageQueryDTO.getPage();
        int pageSize = categoryPageQueryDTO.getPageSize();
        // 先设置pagehelper的分页参数
        PageHelper.startPage(page,pageSize);
        Page<Category> p = categoryMapper.getCategoryPage(categoryPageQueryDTO);

        long total = p.getTotal();
        List result = p.getResult();

        return new PageResult(total,result);
    }

    // 新增分类
    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO,category);
        categoryMapper.addCategory(category);
    }

    // 启用禁用分类
    @Override
    public void updateCategoryStatus(Integer status, Long id) {
        Category category = Category.builder().status(status).id(id).build();
        categoryMapper.updateCategory(category);
    }

    // 更改分类信息
    @Override
    public void updateCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO,category);
        categoryMapper.updateCategory(category);
    }

    // 根据id删除分类
    @Override
    public void deleteCategory(Integer id) {
        Integer setMealCount = categoryMapper.SetMealCountById(id);
        if (setMealCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        Integer DishCount = categoryMapper.DishCountById(id);
        if (DishCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        categoryMapper.deleteCategory(id);
    }

    @Override
    public List<Category> getCategoryList(Integer type) {
       return categoryMapper.getCategoryList(type);
    }
}
