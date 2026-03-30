package com.intelligentaudi.project.service.TestDemo;

import com.intelligentaudi.project.common.utils.JwtUtils;
import com.intelligentaudi.project.common.utils.PasswordUtils;
import com.intelligentaudi.project.system.dto.LoginRequest;
import com.intelligentaudi.project.system.dto.LoginResponse;
import com.intelligentaudi.project.system.entity.User;
import com.intelligentaudi.project.system.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class testdemo1 {

    private final UserServiceImpl userService = new UserServiceImpl();

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private PasswordUtils passwordUtils;

    @Test
    public void testLoginSuccess() {

        // 1 创建请求
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("123456");

        // 2 模拟数据库用户
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("123456");
        user.setRole("admin");

        // 3 mock方法
        UserServiceImpl spyService = spy(userService);

        org.springframework.test.util.ReflectionTestUtils.setField(spyService, "jwtUtils", jwtUtils);
        org.springframework.test.util.ReflectionTestUtils.setField(spyService, "passwordUtils", passwordUtils);

        doReturn(user).when(spyService).getUserByUsernameWithRole("admin");

        when(jwtUtils.generateToken(anyLong(), anyString(), anyString()))
                .thenReturn("test-token");

        // 4 调用方法
        LoginResponse response = spyService.login(request);

        // 5 断言
        assertNotNull(response);
        assertEquals("admin", response.getUsername());
        assertEquals("test-token", response.getToken());
    }
}
