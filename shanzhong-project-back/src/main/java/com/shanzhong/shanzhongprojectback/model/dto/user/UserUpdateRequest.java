package com.shanzhong.shanzhongprojectback.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 手机号(登录凭证，可修改)
     */
    private String userPhone;

    /**
     * 真实姓名(可修改)
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 简介
     */
    private String userProfile;

    /**
     * 用户角色：outlet/admin/finance
     */
    private String userRole;

    /**
     * 关联网点id
     */
    private Long outletId;

    /**
     * 账号状态：1-正常启用，0-冻结/禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}