package com.jingshe.studyroom.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 核销记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("verify_record")
public class VerifyRecord extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long employeeId;

    private LocalDateTime verifyTime;
}
