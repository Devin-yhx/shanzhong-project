package com.shanzhong.shanzhongprojectback.model.dto.user;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户密码重置请求
 *
 * @author 19148
 * @createDate 2026-03-11
 */
@Data
public class UserResetPasswordRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 新密码
     */
    private String newPassword;

    /**
     * 确认新密码
     */
    private String checkNewPassword;
}