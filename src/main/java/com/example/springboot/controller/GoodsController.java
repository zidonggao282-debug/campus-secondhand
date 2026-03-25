package com.example.springboot.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Constants;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Collect;
import com.example.springboot.entity.Goods;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.service.ICollectService;
import com.example.springboot.service.IGoodsService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {

    private static final Logger logger = LoggerFactory.getLogger(GoodsController.class);

    @Resource
    private IGoodsService goodsService;

    @Resource
    private ICollectService collectService;

    @PostMapping
    public Result save(@RequestBody Goods goods) {
        if (goods.getId() == null) {
            Account currentUser = TokenUtils.getCurrentUser();
            if (currentUser == null || currentUser.getId() == null) {
                throw new ServiceException(Constants.CODE_401, "用户未登录");
            }
            goods.setUserId(currentUser.getId());
            goods.setStatus("已上架");
            goods.setNum(0);
        }
        return Result.success(goodsService.saveOrUpdate(goods));
    }

    /**
     * 删除商品
     * 普通用户只能删除自己发布的商品，管理员可以删除任意商品
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 获取商品信息
        Goods goods = goodsService.getById(id);
        if (goods == null) {
            throw new ServiceException(Constants.CODE_404, "商品不存在");
        }

        // 验证权限
        if (StrUtil.equals(currentUser.getRole(), "ROLE_USER")) {
            // 普通用户只能删除自己发布的商品
            if (!goods.getUserId().equals(currentUser.getId())) {
                throw new ServiceException(Constants.CODE_403, "只能删除自己发布的商品");
            }
        }
        // 管理员可以删除任意商品

        logger.info("用户{}正在删除商品，ID: {}, 商品名: {}", currentUser.getUsername(), id, goods.getName());
        return Result.success(goodsService.removeById(id));
    }

    /**
     * 批量删除商品
     * 只有管理员可以批量删除
     */
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 只有管理员可以批量删除
        if (!StrUtil.equals(currentUser.getRole(), "ROLE_ADMIN")) {
            throw new ServiceException(Constants.CODE_403, "只有管理员可以批量删除商品");
        }

        logger.info("管理员{}正在批量删除商品，IDs: {}", currentUser.getUsername(), ids);
        return Result.success(goodsService.removeByIds(ids));
    }

    @GetMapping
    public Result findAll() {
        return Result.success(goodsService.list());
    }

    @GetMapping("/user/{id}")
    public Result findUser(@PathVariable String id) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Goods::getId);
        wrapper.eq(Goods::getUserId,id);
        return Result.success(goodsService.list(wrapper));
    }

    @GetMapping("/front")
    public Result findFront() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Goods::getNum);
        wrapper.eq(Goods::getStatus,"已上架");
        return Result.success(goodsService.list( wrapper.last("LIMIT 12")));
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        Goods goods = goodsService.getById(id);
        if (goods == null) {
            throw new ServiceException(Constants.CODE_404, "商品不存在");
        }

        // 异步更新浏览量，避免阻塞请求
        updateViewCountAsync(id);

        goods.setIsCollected(false);
        // 检查当前用户是否已收藏该商品
        Account currentUser = TokenUtils.getCurrentUser();
        if (ObjectUtil.isNotNull(currentUser)){
            LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Collect::getItemId, id);
            wrapper.eq(Collect::getUserId, currentUser.getId());
            goods.setIsCollected(collectService.getOne(wrapper) != null);
        }
        return Result.success(goods);
    }

    /**
     * 异步更新浏览量
     */
    @Async
    public void updateViewCountAsync(Integer id) {
        try {
            Goods goods = goodsService.getById(id);
            if (goods != null) {
                goods.setNum(goods.getNum() + 1);
                goodsService.updateById(goods);
            }
        } catch (Exception e) {
            logger.warn("更新浏览量失败: {}", e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Goods::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Goods::getName, keyword);
        }

        return Result.success(goodsService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    @GetMapping("/collect/page")
    public Result findCollectPage(@RequestParam(defaultValue = "") String keyword,
                                  @RequestParam Integer pageNum,
                                  @RequestParam Integer pageSize) {

        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId, TokenUtils.getCurrentUser().getId());
        List<Integer> ids = collectService.list(wrapper).stream().map(Collect::getItemId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(ids)) return Result.success(collectService.page(new Page<>(),wrapper));
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotEmpty(keyword),Goods::getName,keyword);
        queryWrapper.in(Goods::getId,ids);
        return Result.success(goodsService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    @GetMapping("/front/page")
    public Result findFrontPage(@RequestParam(defaultValue = "") String keyword,
                                @RequestParam(defaultValue = "0") Integer typeId,
                                @RequestParam(defaultValue = "all") String sortBy,
                                @RequestParam Integer pageNum,
                                @RequestParam Integer pageSize) {

        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goods::getStatus,"已上架");
        if (StrUtil.equals(sortBy,"all")) {
            queryWrapper.orderByDesc(Goods::getId);
        } else if (StrUtil.equals(sortBy,"new")) {
            queryWrapper.orderByDesc(Goods::getDate);
        } else if (StrUtil.equals(sortBy,"price")) {
            queryWrapper.orderByAsc(Goods::getPrice);
        }
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Goods::getName, keyword);
        }
        if (typeId!=0) {
            queryWrapper.eq(Goods::getTypeId, typeId);
        }
        return Result.success(goodsService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}
