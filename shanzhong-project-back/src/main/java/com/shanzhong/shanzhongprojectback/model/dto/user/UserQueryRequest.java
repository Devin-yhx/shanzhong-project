package com.shanzhong.shanzhongprojectback.model.dto.user;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String userName;

    /**
     * 手机号
     */
    private String userPhone;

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
     * 网点名称（用于模糊搜索）
     */
    private String outletName;

    /**
     * 账号状态：1-正常启用，0-冻结/禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}