package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetMealMapper setMealMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        // 首先判断 购物车 是否存在该商品
        ShoppingCart shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.getShoppingCartList(shoppingCart);
        // 如果存在 商品数量直接加一 然后更新数据库
        if (shoppingCartList != null && shoppingCartList.size() > 0) {
            ShoppingCart cart = shoppingCartList.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.update(cart);
            return;
        }
        // 如果不存在 则在购物车添加新的cart
        Long dishId = shoppingCartDTO.getDishId();
        Long setmealId = shoppingCartDTO.getSetmealId();
        if (dishId != null) {
            // 如果是菜品类型 那么就查菜品表 获得数据
            DishVO dish = dishMapper.getDishWithCategoryById(dishId);
            ShoppingCart cart = ShoppingCart.builder()
                    .dishId(dishId)
                    .image(dish.getImage())
                    .amount(dish.getPrice())
                    .name(dish.getName())
                    .number(1)
                    .dishFlavor(shoppingCartDTO.getDishFlavor())
                    .userId(BaseContext.getCurrentId())
                    .createTime(LocalDateTime.now())
                    .build();
            shoppingCartMapper.insert(cart);
        } else {
            // 如果是套餐类型 那么就查套餐表
            SetmealVO setMeal = setMealMapper.getSetMealById(setmealId);
            ShoppingCart cart = ShoppingCart.builder()
                    .setmealId(setmealId)
                    .image(setMeal.getImage())
                    .amount(setMeal.getPrice())
                    .name(setMeal.getName())
                    .number(1)
                    .userId(BaseContext.getCurrentId())
                    .dishFlavor(shoppingCartDTO.getDishFlavor())
                    .createTime(LocalDateTime.now())
                    .build();
            shoppingCartMapper.insert(cart);
        }
    }

    @Override
    public List<ShoppingCart> getShoppingCartList() {
        ShoppingCart cart = new ShoppingCart();
        cart.setUserId(BaseContext.getCurrentId());
        return shoppingCartMapper.getShoppingCartList(cart);
    }

    @Override
    public void cleanShoppingCart() {
        ShoppingCart cart = new ShoppingCart();
        cart.setUserId(BaseContext.getCurrentId());
        shoppingCartMapper.deleteAll(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOneShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart condition = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,condition);
        condition.setUserId(BaseContext.getCurrentId());

        // 根据条件查询购物车商品
        ShoppingCart shoppingCart = shoppingCartMapper.getByCondition(condition);
        if (shoppingCart == null) {
            throw new ShoppingCartBusinessException("购物车中不存在该商品");
        }

        Integer number = shoppingCart.getNumber();
        if (number == 1){
            shoppingCartMapper.deleteById(shoppingCart.getId());
        } else {
            shoppingCart.setNumber(number - 1);
            shoppingCartMapper.update(shoppingCart);
        }
    }
}
