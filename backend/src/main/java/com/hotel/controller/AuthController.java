package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.dto.LoginDTO;
import com.hotel.dto.RegisterDTO;
import com.hotel.entity.SysUser;
import com.hotel.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;

    @PostMapping("/login")
    public Result<SysUser> login(@Valid @RequestBody LoginDTO dto) {
        SysUser user = userService.login(dto);
        return Result.success("登录成功", user);
    }

    @PostMapping("/register")
    public Result<SysUser> register(@Valid @RequestBody RegisterDTO dto) {
        SysUser user = userService.register(dto);
        return Result.success("注册成功", user);
    }
}
