package com.schulte.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("scores")
public class Score {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer gridSize;

    private String contentType;

    private String orderType;

    private Long timeUsed;

    private Integer isCompleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
