package com.jingshe.studyroom.controller.admin;

import com.jingshe.studyroom.common.result.Result;
import com.jingshe.studyroom.dto.EmployeeLoginDTO;
import com.jingshe.studyroom.service.EmployeeService;
import com.jingshe.studyroom.vo.EmployeeLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/employee")
@RequiredArgsConstructor
@Tag(name = "管理端-员工")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/login")
    @Operation(summary = "员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody @Valid EmployeeLoginDTO dto) {
        return Result.success(employeeService.login(dto));
    }
}
