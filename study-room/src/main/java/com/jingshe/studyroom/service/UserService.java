package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.UserLoginDTO;
import com.jingshe.studyroom.vo.UserLoginVO;

public interface UserService {

    UserLoginVO login(UserLoginDTO dto);
}
