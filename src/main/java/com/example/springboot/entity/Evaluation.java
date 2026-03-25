package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("evaluation")
public class Evaluation implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer orderId;        // 订单ID

    private Integer goodsId;        // 商品ID

    private Integer fromUserId;     // 评价者ID

    private Integer toUserId;       // 被评价者ID

    private Integer score;          // 评分 1-5

    private String content;         // 评价内容

    private String type;            // 类型: 买家评价/卖家评价

    private String createTime;      // 评价时间
}
