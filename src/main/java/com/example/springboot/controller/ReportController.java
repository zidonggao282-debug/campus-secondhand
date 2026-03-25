package com.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Constants;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Report;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.service.IGoodsService;
import com.example.springboot.service.IReportService;
import com.example.springboot.utils.TokenUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @Resource
    private IReportService reportService;

    @Resource
    private IGoodsService goodsService;

    /**
     * 举报商品
     */
    @PostMapping
    public Result save(@RequestBody Report report) {
        Account currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            throw new ServiceException(Constants.CODE_401, "请先登录");
        }

        // 验证商品
        Goods goods = goodsService.getById(report.getGoodsId());
        if (goods == null) {
            throw new ServiceException(Constants.CODE_404, "商品不存在");
        }

        // 不能举报自己
        if (goods.getUserId().equals(currentUser.getId())) {
            throw new ServiceException(Constants.CODE_400, "不能举报自己发布的商品");
        }

        // 设置举报信息
        report.setUserId(currentUser.getId());
        report.setReportedUserId(goods.getUserId());
        report.setStatus("待处理");
        report.setCreateTime(DateUtil.now());

        // 检查是否已举报过
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getGoodsId, report.getGoodsId());
        wrapper.eq(Report::getUserId, currentUser.getId());
        if (reportService.count(wrapper) > 0) {
            throw new ServiceException(Constants.CODE_400, "您已经举报过此商品");
        }

        logger.info("用户{}举报商品{}，原因: {}", currentUser.getUsername(), report.getGoodsId(), report.getReason());
        return Result.success(reportService.save(report));
    }

    /**
     * 处理举报（管理员）
     */
    @PutMapping("/handle/{id}")
    public Result handle(@PathVariable Integer id, @RequestBody Report report) {
        Account currentUser = TokenUtils.getCurrentUser();

        // 验证权限
        if (!StrUtil.equals(currentUser.getRole(), "ROLE_ADMIN")) {
            throw new ServiceException(Constants.CODE_403, "只有管理员可以处理举报");
        }

        Report existingReport = reportService.getById(id);
        if (existingReport == null) {
            throw new ServiceException(Constants.CODE_404, "举报不存在");
        }

        // 更新处理结果
        existingReport.setStatus(report.getStatus());
        existingReport.setResult(report.getResult());
        existingReport.setHandleTime(DateUtil.now());

        logger.info("管理员{}处理举报{}，结果: {}", currentUser.getUsername(), id, report.getStatus());
        return Result.success(reportService.updateById(existingReport));
    }

    /**
     * 获取我的举报记录
     */
    @GetMapping("/my")
    public Result findMyReports() {
        Account currentUser = TokenUtils.getCurrentUser();
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getUserId, currentUser.getId());
        wrapper.orderByDesc(Report::getCreateTime);
        return Result.success(reportService.list(wrapper));
    }

    /**
     * 获取商品的举报数量
     */
    @GetMapping("/goods/{goodsId}/count")
    public Result getReportCount(@PathVariable Integer goodsId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getGoodsId, goodsId);
        wrapper.eq(Report::getStatus, "待处理");
        return Result.success(reportService.count(wrapper));
    }

    /**
     * 分页查询举报（后台管理）
     */
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String status,
                           @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Report> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Report::getCreateTime);

        if (StrUtil.isNotBlank(status)) {
            queryWrapper.eq(Report::getStatus, status);
        }

        return Result.success(reportService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }

    /**
     * 获取所有待处理的举报
     */
    @GetMapping("/pending")
    public Result findPending() {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getStatus, "待处理");
        wrapper.orderByDesc(Report::getCreateTime);
        return Result.success(reportService.list(wrapper));
    }
}
