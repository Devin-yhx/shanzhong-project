package com.shanzhong.shanzhongprojectback.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserAddRequest implements Serializable {

    /**
     * 手机号(登录凭证)
     */
    private String userPhone;

    /**
     * 真实姓名
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户简介
     */
    private String userProfile;

    /**
     * 用户角色: outlet, admin, finance
     */
    private String userRole;

    /**
     * 关联网点id (必填)
     */
    private Long outletId;

    /**
     * 密码
     */
    private String userPassword;

    /**
     * 确认密码
     */
    private String checkPassword;

    /**
     * 账号状态：1-正常启用，0-冻结/禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}