package com.jingshe.studyroom.service;

import com.jingshe.studyroom.dto.AreaDTO;
import com.jingshe.studyroom.entity.Area;

import java.util.List;

public interface AreaService {

    List<Area> listByStore(Long storeId);

    void save(AreaDTO dto);

    void update(AreaDTO dto);

    void delete(Long id);
}
