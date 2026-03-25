package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Constants;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.service.IUserService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Resource
    private IUserService userService;

    /**
     * 保存或更新用户
     * 普通用户只能更新自己的信息，管理员可以更新所有用户
     */
    @PostMapping
    public Result save(@RequestBody User user) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 验证权限
        if (currentUser == null) {
            throw new ServiceException(Constants.CODE_401, "请先登录");
        }

        // 如果是普通用户，只能修改自己的信息
        if (StrUtil.equals(currentUser.getRole(), "ROLE_USER")) {
            // 非管理员只能修改自己的ID对应的用户
            if (user.getId() == null || !user.getId().equals(currentUser.getId())) {
                // 如果传了ID但不匹配自己的ID，则拒绝
                if (user.getId() != null) {
                    throw new ServiceException(Constants.CODE_403, "只能修改自己的信息");
                }
                // 没传ID则设置为自己的ID
                user.setId(currentUser.getId());
            }
        }
        // 管理员可以修改任意用户

        logger.info("用户{}正在修改用户信息，ID: {}", currentUser.getUsername(), user.getId());
        return Result.success(userService.saveOrUpdate(user));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 验证权限：普通用户只能删除自己，管理员可以删除任意用户
        if (StrUtil.equals(currentUser.getRole(), "ROLE_USER")) {
            if (!id.equals(currentUser.getId())) {
                throw new ServiceException(Constants.CODE_403, "只能删除自己的账号");
            }
        }

        logger.info("用户{}正在删除用户，ID: {}", currentUser.getUsername(), id);
        return Result.success(userService.removeById(id));
    }

    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 只有管理员可以批量删除
        if (!StrUtil.equals(currentUser.getRole(), "ROLE_ADMIN")) {
            throw new ServiceException(Constants.CODE_403, "只有管理员可以批量删除用户");
        }

        logger.info("管理员{}正在批量删除用户，IDs: {}", currentUser.getUsername(), ids);
        return Result.success(userService.removeByIds(ids));
    }

    @GetMapping
    public Result findAll() {
        return Result.success(userService.list());
    }

    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(User::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(User::getNickname, keyword);
        }

        return Result.success(userService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

}
