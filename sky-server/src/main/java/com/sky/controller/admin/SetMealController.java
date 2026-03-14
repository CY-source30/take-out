package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.SetmealVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/setmeal")
@Slf4j
@Api("套餐相关接口")
public class SetMealController {

    @Autowired
    private SetMealService setMealService;

    @ApiOperation("套餐分页查询接口")
    @GetMapping("/page")
    public Result<PageResult> getSetMealList(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("分页查询的参数为{}", setmealPageQueryDTO);
        PageResult pr = setMealService.getSetMealList(setmealPageQueryDTO);
        return Result.success(pr);
    }

    @ApiOperation("新增套餐接口")
    @PostMapping
    @CacheEvict(cacheNames = "setMealCache",key = "#setmealDTO.categoryId")
    public Result addSetMeal(@RequestBody SetmealDTO setmealDTO) {
        log.info("新增套餐的信息为{}",setmealDTO);
        setMealService.addSetMeal(setmealDTO);
        return Result.success();
    }

    @ApiOperation("根据id查询套餐")
    @GetMapping("/{id}")
    public Result<SetmealVO> getSetMealById(@PathVariable Long id) {
        log.info("需要查找的套餐id为:{}",id);
        SetmealVO setmealVO =setMealService.getSetMealById(id);
        return Result.success(setmealVO);
    }

    @ApiOperation("批量删除套餐")
    @DeleteMapping
    @CacheEvict(cacheNames = "setMealCache",allEntries = true)
    public Result deleteSetMealById(@RequestParam List<Long> ids) {
        log.info("需要删除的id为{}",ids);
        setMealService.deleteSetMealById(ids);
        return Result.success();
    }

    @ApiOperation("修改菜品套餐")
    @PutMapping
    @CacheEvict(cacheNames = "setMealCache",allEntries = true)
    public Result updateSetMeal(@RequestBody SetmealDTO setmealDTO) {
        log.info("修改的菜品套餐信息为：{}",setmealDTO);
        setMealService.updateSetMeal(setmealDTO);
        return Result.success();
    }

    @ApiOperation("修改菜品套餐起售状态")
    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = "setMealCache",allEntries = true)
    public Result updateSetMealStatus(@PathVariable Integer status,@RequestParam Long id) {
        log.info("修改的套餐id为{},需要修改状态为{}",status,id == 1 ? "起售" : "停售");
        setMealService.updateSetMealStatus(status,id);
        return Result.success();
    }
}
