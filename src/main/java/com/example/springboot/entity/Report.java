package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("report")
public class Report implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer goodsId;         // 被举报商品ID

    private Integer userId;         // 举报人ID

    private Integer reportedUserId; // 被举报人ID

    private String reason;          // 举报原因

    private String content;         // 详细说明

    private String status;          // 状态: 待处理/已处理/已驳回

    private String result;          // 处理结果

    private String createTime;     // 举报时间

    private String handleTime;      // 处理时间
}
