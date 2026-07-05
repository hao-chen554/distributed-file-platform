package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.fileplatform.enums.UserRole;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_user")
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {
    @TableId
    private Long id;
    private String username;
    private String password;
    private UserRole role;
    private Integer enabled;
}
