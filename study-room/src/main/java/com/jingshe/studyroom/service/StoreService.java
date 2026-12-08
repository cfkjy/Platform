package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.StoreDTO;
import com.jingshe.studyroom.entity.Store;

import java.util.List;

public interface StoreService {

    List<Store> list(Integer status);

    Store getById(Long id);

    void save(StoreDTO dto);

    void update(StoreDTO dto);

    void updateStatus(Long id, Integer status);
}
