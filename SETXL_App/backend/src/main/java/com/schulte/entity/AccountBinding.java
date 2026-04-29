package com.schulte.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("account_bindings")
public class AccountBinding {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String platform;

    private String platformAccount;

    private String platformNickname;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
