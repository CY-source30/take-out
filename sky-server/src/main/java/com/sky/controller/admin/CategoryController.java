package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/category")
@Slf4j
@Api("分类管理接口")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @ApiOperation("分页查询分类接口")
    @GetMapping("/page")
    public Result<PageResult> getCategoryPage(CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("查询的参数为{}", categoryPageQueryDTO);
        PageResult pr = categoryService.getCategoryPage(categoryPageQueryDTO);
        return Result.success(pr);
    }

    @ApiOperation("新增分类接口")
    @PostMapping
    public Result addCategory(@RequestBody CategoryDTO categoryDTO) {
        log.info("新增分类参数为{}", categoryDTO);
        categoryService.addCategory(categoryDTO);
        return Result.success();
    }

    @ApiOperation("启用禁用分类接口")
    @PostMapping("/status/{status}")
    public Result updateCategoryStatus(@PathVariable Integer status, Long id) {
        log.info("操作的分类id为{},状态为{}", id, status);
        categoryService.updateCategoryStatus(status, id);
        return Result.success();
    }

    @ApiOperation("更新分类接口")
    @PutMapping
    public Result updateCategory(@RequestBody CategoryDTO categoryDTO) {
        log.info("更新分类的参数为{}", categoryDTO);
        categoryService.updateCategory(categoryDTO);
        return Result.success();
    }

    @ApiOperation("根据id删除接口")
    @DeleteMapping
    public Result deleteCategory(@RequestParam Integer id) {
        log.info("删除的分类id为{}", id);
        categoryService.deleteCategory(id);
        return Result.success();
    }

    @ApiOperation("根据类型查询分类")
    @GetMapping("/list")
    public Result getCategoryList(@RequestParam Integer type) {
        log.info("需要查询的类型是{}", type);
        List<Category> categoryList = categoryService.getCategoryList(type);
        return Result.success(categoryList);
    }
}
