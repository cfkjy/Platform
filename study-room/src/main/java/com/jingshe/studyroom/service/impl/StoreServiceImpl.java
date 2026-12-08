package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.StoreDTO;
import com.jingshe.studyroom.entity.Store;
import com.jingshe.studyroom.mapper.StoreMapper;
import com.jingshe.studyroom.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreMapper storeMapper;

    @Override
    public List<Store> list(Integer status) {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>()
                .eq(status != null, Store::getStatus, status)
                .orderByAsc(Store::getId));
    }

    @Override
    public Store getById(Long id) {
        Store store = storeMapper.selectById(id);
        if (store == null) {
            throw new BusinessException("门店不存在");
        }
        return store;
    }

    @Override
    public void save(StoreDTO dto) {
        Store store = Store.builder()
                .name(dto.getName())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .openTime(dto.getOpenTime())
                .closeTime(dto.getCloseTime())
                .status(dto.getStatus() == null ? BizConstant.STORE_OPEN : dto.getStatus())
                .build();
        storeMapper.insert(store);
    }

    @Override
    public void update(StoreDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("门店 id 不能为空");
        }
        Store store = Store.builder()
                .id(dto.getId())
                .name(dto.getName())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .openTime(dto.getOpenTime())
                .closeTime(dto.getCloseTime())
                .status(dto.getStatus())
                .build();
        storeMapper.updateById(store);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Store store = Store.builder().id(id).status(status).build();
        storeMapper.updateById(store);
    }
}
