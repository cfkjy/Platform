package com.jingshe.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 区域
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("area")
public class Area extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long storeId;

    private String name;

    private String description;

    /** 每小时单价 */
    private BigDecimal price;

    private Integer sort;

    private Integer status;
}
