package com.hotel.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.entity.SysUser;
import com.hotel.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        int maxRetries = 10;
        for (int i = 1; i <= maxRetries; i++) {
            try {
                initAdmin();
                return;
            } catch (Exception e) {
                log.warn("数据库连接尝试 {}/{} 失败: {}", i, maxRetries, e.getMessage());
                if (i == maxRetries) {
                    log.error("数据库连接重试耗尽，admin初始化失败");
                    return;
                }
                try {
                    Thread.sleep(3000L * i);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private void initAdmin() {
        SysUser admin = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
        if (admin != null) {
            boolean passwordMatch = false;
            try {
                passwordMatch = passwordEncoder.matches("123456", admin.getPassword());
            } catch (Exception e) {
                log.warn("admin密码格式异常，将重新编码");
            }
            if (!passwordMatch) {
                admin.setPassword(passwordEncoder.encode("123456"));
                userMapper.updateById(admin);
                log.info("已修复admin用户密码(BCrypt编码)");
            } else {
                log.info("admin用户密码验证通过");
            }
        } else {
            SysUser newAdmin = new SysUser();
            newAdmin.setUsername("admin");
            newAdmin.setPassword(passwordEncoder.encode("123456"));
            newAdmin.setNickname("系统管理员");
            newAdmin.setRole("ADMIN");
            newAdmin.setStatus(1);
            userMapper.insert(newAdmin);
            log.info("已创建admin管理员账号");
        }
    }
}
