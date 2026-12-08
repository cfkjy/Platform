package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.EmployeeLoginDTO;
import com.jingshe.studyroom.entity.Employee;
import com.jingshe.studyroom.vo.EmployeeLoginVO;

public interface EmployeeService {

    EmployeeLoginVO login(EmployeeLoginDTO dto);

    Employee getCurrent();
}
