package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.DeleteRequest;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.user.*;
import com.shanzhong.shanzhongprojectback.model.entity.User;
import com.shanzhong.shanzhongprojectback.model.vo.LoginUserVO;
import com.shanzhong.shanzhongprojectback.model.vo.UserVO;
import com.shanzhong.shanzhongprojectback.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.throwIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        String userPhone = userRegisterRequest.getUserPhone();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        String userName = userRegisterRequest.getUserName();
        String userRole = userRegisterRequest.getUserRole();
        Long outletId = userRegisterRequest.getOutletId();
        long result = userService.userRegister(userPhone, userPassword, checkPassword, userName, userRole, outletId);
        return ResultUtils.success(result);
    }

    /**
     * 用户登陆
     */
    @PostMapping("/login")
    public BaseResponse<LoginUserVO> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        String userPhone = userLoginRequest.getUserPhone();
        String userPassword = userLoginRequest.getUserPassword();
        LoginUserVO loginUserVO = userService.userLogin(userPhone, userPassword, request);
        return ResultUtils.success(loginUserVO);
    }

    /**
     * 获取当前用户
     */
    @GetMapping("/get/login")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(user));
    }

    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.userLogout(request);
        return ResultUtils.success(result);
    }

    /**
     * 创建用户
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest) {
        ThrowUtils.throwIf(userAddRequest == null, ErrorCode.PARAMS_ERROR);
        String userPhone = userAddRequest.getUserPhone();
        String userPassword = userAddRequest.getUserPassword();
        String checkPassword = userAddRequest.getCheckPassword();
        String userName = userAddRequest.getUserName();
        String userRole = userAddRequest.getUserRole();
        Long outletId = userAddRequest.getOutletId();
        
        long result = userService.addUser(userPhone, userPassword, checkPassword, userName, userRole, outletId);
        return ResultUtils.success(result);
    }

    /**
     * 根据 id 获取用户（仅管理员）
     */
    @GetMapping("/get")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<User> getUserById(long id) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        User user = userService.getById(id);
        ThrowUtils.throwIf(user == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(user);
    }

    /**
     * 根据 id 获取包装类
     */
    @GetMapping("/get/vo")
    public BaseResponse<UserVO> getUserVOById(long id) {
        BaseResponse<User> response = getUserById(id);
        User user = response.getData();
        return ResultUtils.success(userService.getUserVO(user));
    }

    /**
     * 删除用户
     */
    @PostMapping("/delete")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean b = userService.removeById(deleteRequest.getId());
        return ResultUtils.success(b);
    }

    /**
     * 更新用户
     */
    @PostMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest) {
        boolean result = userService.updateUser(userUpdateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取用户封装列表（仅管理员）
     *
     * @param userQueryRequest 查询请求参数
     */
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<UserVO>> listUserVOByPage(@RequestBody UserQueryRequest userQueryRequest) {
        ThrowUtils.throwIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = userQueryRequest.getCurrent();
        long pageSize = userQueryRequest.getPageSize();
        Page<User> userPage = userService.page(new Page<>(current, pageSize),
                userService.getQueryWrapper(userQueryRequest));
        Page<UserVO> userVOPage = new Page<>(current, pageSize, userPage.getTotal());
        List<UserVO> userVOList = userService.getUserVOList(userPage.getRecords());
        userVOPage.setRecords(userVOList);
        return ResultUtils.success(userVOPage);
    }

    /**
     * 启用用户
     */
    @PostMapping("/enable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> enableUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        user.setId(deleteRequest.getId());
        user.setStatus(UserConstant.USER_STATUS_ENABLED);
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 禁用用户
     */
    @PostMapping("/disable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> disableUser(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = new User();
        user.setId(deleteRequest.getId());
        user.setStatus(UserConstant.USER_STATUS_DISABLED);
        boolean result = userService.updateById(user);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**
     * 密码重置
     * 支持两种场景：
     * 1. 用户自己修改密码：需要传入原密码和新密码
     * 2. 管理员重置用户密码：需要传入用户ID或手机号，不需要原密码
     */
    @PostMapping("/reset-password")
    public BaseResponse<Boolean> resetPassword(@RequestBody UserResetPasswordRequest userResetPasswordRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(userResetPasswordRequest == null, ErrorCode.PARAMS_ERROR);
        boolean result = userService.resetPassword(userResetPasswordRequest, request);
        return ResultUtils.success(result);
    }

}
