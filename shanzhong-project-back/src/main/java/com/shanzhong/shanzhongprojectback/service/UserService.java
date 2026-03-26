package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserResetPasswordRequest;
import com.shanzhong.shanzhongprojectback.model.dto.user.UserUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.User;
import com.shanzhong.shanzhongprojectback.model.vo.LoginUserVO;
import com.shanzhong.shanzhongprojectback.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author 19148
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2026-03-02 12:51:26
*/
public interface UserService extends IService<User> {
    /**
     * 用户注册
     *
     * @param userPhone     手机号(登录凭证)
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @param userName      真实姓名
     * @param userRole      用户角色
     * @param outletId      关联网点id
     * @return 新用户 id
     */
    long userRegister(String userPhone, String userPassword, String checkPassword, String userName, String userRole, Long outletId);


    /**
     * 密码加密
     *
     * @param userPassword  用户密码
     * @return 加密后的密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 用户登录
     *
     * @param userPhone    手机号
     * @param userPassword 用户密码
     * @param request
     * @return 脱敏后的用户信息
     */
    LoginUserVO userLogin(String userPhone, String userPassword, HttpServletRequest request);


    /**
     * 获取当前登录用户
     *
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 获取脱敏的已登录用户信息
     *
     * @return
     */
    LoginUserVO getLoginUserVO(User user);


    /**
     * 用户注销
     *
     * @param request
     * @return
     */
    boolean userLogout(HttpServletRequest request);


    UserVO getUserVO(User user);

    List<UserVO> getUserVOList(List<User> userList);

    QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest);
    
    /**
     * 管理员添加用户（带密码）
     *
     * @param userPhone     手机号(登录凭证)
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @param userName      真实姓名
     * @param userRole      用户角色
     * @param outletId      关联网点id
     * @return 新用户 id
     */
    long addUser(String userPhone, String userPassword, String checkPassword, String userName, String userRole, Long outletId);

    /**
     * 密码重置
     *
     * @param userResetPasswordRequest 密码重置请求
     * @param request                  HTTP请求
     * @return 是否成功
     */
    boolean resetPassword(UserResetPasswordRequest userResetPasswordRequest, HttpServletRequest request);

    /**
     * 更新用户（带手机号唯一性校验）
     *
     * @param userUpdateRequest 用户更新请求
     * @return 是否成功
     */
    boolean updateUser(UserUpdateRequest userUpdateRequest);
}
