package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Constants;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Evaluation;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Orders;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.service.IEvaluationService;
import com.example.springboot.service.IGoodsService;
import com.example.springboot.service.IOrdersService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/evaluation")
public class EvaluationController {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationController.class);

    @Resource
    private IEvaluationService evaluationService;

    @Resource
    private IOrdersService ordersService;

    @Resource
    private IGoodsService goodsService;

    /**
     * 添加评价
     */
    @PostMapping
    public Result save(@RequestBody Evaluation evaluation) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            throw new ServiceException(Constants.CODE_401, "请先登录");
        }

        // 验证订单
        Orders order = ordersService.getById(evaluation.getOrderId());
        if (order == null) {
            throw new ServiceException(Constants.CODE_404, "订单不存在");
        }

        // 验证是否是订单相关人员
        if (!order.getFromId().equals(currentUser.getId()) && !order.getToId().equals(currentUser.getId())) {
            throw new ServiceException(Constants.CODE_403, "无权评价此订单");
        }

        // 设置评价信息
        evaluation.setFromUserId(currentUser.getId());
        evaluation.setCreateTime(DateUtil.now());

        // 判断是买家评价还是卖家评价
        if (order.getFromId().equals(currentUser.getId())) {
            evaluation.setToUserId(order.getToId());
            evaluation.setType("买家评价");
        } else {
            evaluation.setToUserId(order.getFromId());
            evaluation.setType("卖家评价");
        }

        logger.info("用户{}对订单{}发布评价", currentUser.getUsername(), evaluation.getOrderId());
        return Result.success(evaluationService.save(evaluation));
    }

    /**
     * 删除评价（仅管理员或评价者本人可删除）
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Account currentUser = TokenUtils.getCurrentUser();
        Evaluation evaluation = evaluationService.getById(id);

        if (evaluation == null) {
            throw new ServiceException(Constants.CODE_404, "评价不存在");
        }

        // 验证权限
        if (!StrUtil.equals(currentUser.getRole(), "ROLE_ADMIN")
                && !evaluation.getFromUserId().equals(currentUser.getId())) {
            throw new ServiceException(Constants.CODE_403, "无权删除此评价");
        }

        logger.info("用户{}删除评价，ID: {}", currentUser.getUsername(), id);
        return Result.success(evaluationService.removeById(id));
    }

    /**
     * 获取商品的所有评价
     */
    @GetMapping("/goods/{goodsId}")
    public Result findByGoods(@PathVariable Integer goodsId) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getGoodsId, goodsId);
        wrapper.orderByDesc(Evaluation::getCreateTime);
        return Result.success(evaluationService.list(wrapper));
    }

    /**
     * 获取用户收到的评价
     */
    @GetMapping("/user/{userId}")
    public Result findByUser(@PathVariable Integer userId) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getToUserId, userId);
        wrapper.orderByDesc(Evaluation::getCreateTime);
        return Result.success(evaluationService.list(wrapper));
    }

    /**
     * 获取用户的评价统计
     */
    @GetMapping("/user/{userId}/stats")
    public Result getUserStats(@PathVariable Integer userId) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Evaluation::getToUserId, userId);

        List<Evaluation> evaluations = evaluationService.list(wrapper);

        int total = evaluations.size();
        double avgScore = evaluations.stream().mapToInt(Evaluation::getScore).average().orElse(0);

        // 统计各评分数量
        long fiveStar = evaluations.stream().filter(e -> e.getScore() == 5).count();
        long fourStar = evaluations.stream().filter(e -> e.getScore() == 4).count();
        long threeStar = evaluations.stream().filter(e -> e.getScore() == 3).count();
        long twoStar = evaluations.stream().filter(e -> e.getScore() == 2).count();
        long oneStar = evaluations.stream().filter(e -> e.getScore() == 1).count();

        return Result.success(java.util.Map.of(
                "total", total,
                "avgScore", Math.round(avgScore * 10) / 10.0,
                "fiveStar", fiveStar,
                "fourStar", fourStar,
                "threeStar", threeStar,
                "twoStar", twoStar,
                "oneStar", oneStar
        ));
    }

    /**
     * 分页查询评价（后台管理）
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Evaluation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Evaluation::getCreateTime);

        return Result.success(evaluationService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}
