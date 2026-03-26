package com.shanzhong.shanzhongprojectback.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserRegisterRequest implements Serializable {

    private static final long serialVersionUID = 3191241716373120793L;

    /**
     * 手机号(登录凭证)
     */
    private String userPhone;

    /**
     * 密码
     */
    private String userPassword;

    /**
     * 确认密码
     */
    private String checkPassword;

    /**
     * 真实姓名
     */
    private String userName;

    /**
     * 用户角色
     */
    private String userRole;

    /**
     * 关联网点id (必填)
     */
    private Long outletId;
}