package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminDishController")
@RequestMapping("/admin/dish")
@Slf4j
@Api("菜品相关接口")
public class DishController {

    @Autowired
    private DishService dishService;

    @ApiOperation("菜品分页查询接口")
    @GetMapping("/page")
    public Result<PageResult> getDishPage(DishPageQueryDTO dishPageQueryDTO) {
        log.info("菜品分页查询参数:{}",dishPageQueryDTO);
        PageResult pageResult = dishService.getDishPage(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    @ApiOperation("根据分类id查询菜品接口")
    @GetMapping("/list")
    public Result getDishByCategoryId(@RequestParam long categoryId) {
        List<Dish> dish = dishService.getDishByCategoryId(categoryId);
        return Result.success(dish);
    }

    @ApiOperation("根据菜品Id查询接口")
    @GetMapping("/{id}")
    public Result<DishVO> getDishById(@PathVariable long id) {
        DishVO dishVO = dishService.getDishById(id);
        return Result.success(dishVO);
    }

    @ApiOperation("修改菜品")
    @PutMapping
    public Result updateDish(@RequestBody DishDTO dishDTO) {
        dishService.updateDish(dishDTO);
        return Result.success();
    }

    @ApiOperation("菜品的起售、停售")
    @PostMapping("/status/{status}")
    public Result updateDishStatus(@PathVariable Integer status,@RequestParam long id) {
        log.info("修改的菜品id：{},修改后的状态为{}",id,status);
        dishService.updateDishStatus(id,status);
        return Result.success();
    }

    @ApiOperation("批量删除菜品")
    @DeleteMapping
    public Result deleteDishById(@RequestParam List<Long> ids) {
        log.info("需要删除的菜品id为:{}",ids);
        dishService.deleteDishById(ids);
        return Result.success();
    }

    @ApiOperation("新增菜品")
    @PostMapping
    public Result addDish(@RequestBody DishDTO dishDTO) {
        log.info("新增的菜品信息为:{}", dishDTO);
        dishService.addDish(dishDTO);
        return Result.success();
    }
}
