package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingshe.studyroom.common.constant.JwtClaimsConstant;
import com.jingshe.studyroom.common.constant.MessageConstant;
import com.jingshe.studyroom.common.context.BaseContext;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.EmployeeLoginDTO;
import com.jingshe.studyroom.entity.Employee;
import com.jingshe.studyroom.mapper.EmployeeMapper;
import com.jingshe.studyroom.properties.JwtProperties;
import com.jingshe.studyroom.service.EmployeeService;
import com.jingshe.studyroom.util.JwtUtil;
import com.jingshe.studyroom.vo.EmployeeLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final JwtProperties jwtProperties;

    @Override
    public EmployeeLoginVO login(EmployeeLoginDTO dto) {
        Employee employee = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getUsername, dto.getUsername()));
        if (employee == null) {
            throw new BusinessException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        String password = DigestUtils.md5DigestAsHex(dto.getPassword().getBytes(StandardCharsets.UTF_8));
        if (!password.equals(employee.getPassword())) {
            throw new BusinessException(MessageConstant.PASSWORD_ERROR);
        }
        if (employee.getStatus() == null || employee.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(), claims);

        return EmployeeLoginVO.builder()
                .id(employee.getId())
                .username(employee.getUsername())
                .name(employee.getName())
                .storeId(employee.getStoreId())
                .token(token)
                .build();
    }

    @Override
    public Employee getCurrent() {
        Long id = BaseContext.getCurrentId();
        if (id == null) {
            throw new BusinessException(MessageConstant.UNAUTHORIZED);
        }
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        return employee;
    }
}
