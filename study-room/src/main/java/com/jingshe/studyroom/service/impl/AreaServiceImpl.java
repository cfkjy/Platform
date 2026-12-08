package com.jingshe.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingshe.studyroom.common.constant.BizConstant;
import com.jingshe.studyroom.common.exception.BusinessException;
import com.jingshe.studyroom.dto.AreaDTO;
import com.jingshe.studyroom.entity.Area;
import com.jingshe.studyroom.entity.Seat;
import com.jingshe.studyroom.mapper.AreaMapper;
import com.jingshe.studyroom.mapper.SeatMapper;
import com.jingshe.studyroom.service.AreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AreaServiceImpl implements AreaService {

    private final AreaMapper areaMapper;
    private final SeatMapper seatMapper;

    @Override
    public List<Area> listByStore(Long storeId) {
        return areaMapper.selectList(new LambdaQueryWrapper<Area>()
                .eq(Area::getStoreId, storeId)
                .orderByAsc(Area::getSort)
                .orderByAsc(Area::getId));
    }

    @Override
    public void save(AreaDTO dto) {
        Area area = Area.builder()
                .storeId(dto.getStoreId())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .sort(dto.getSort() == null ? 0 : dto.getSort())
                .status(dto.getStatus() == null ? 1 : dto.getStatus())
                .build();
        areaMapper.insert(area);
    }

    @Override
    public void update(AreaDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("区域 id 不能为空");
        }
        Area area = Area.builder()
                .id(dto.getId())
                .storeId(dto.getStoreId())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .sort(dto.getSort())
                .status(dto.getStatus())
                .build();
        areaMapper.updateById(area);
    }

    @Override
    public void delete(Long id) {
        Long seatCount = seatMapper.selectCount(new LambdaQueryWrapper<Seat>()
                .eq(Seat::getAreaId, id));
        if (seatCount != null && seatCount > 0) {
            throw new BusinessException("该区域下还有座位，请先删除座位");
        }
        areaMapper.deleteById(id);
    }
}
