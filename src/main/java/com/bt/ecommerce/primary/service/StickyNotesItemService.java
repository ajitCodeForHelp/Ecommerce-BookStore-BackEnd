package com.bt.ecommerce.primary.service;

import com.bt.ecommerce.bean.DataTableResponsePacket;
import com.bt.ecommerce.bean.KeyValueDto;
import com.bt.ecommerce.exception.BadRequestException;
import com.bt.ecommerce.primary.dto.AbstractDto;
import com.bt.ecommerce.primary.dto.StickyNotesItemDto;
import com.bt.ecommerce.primary.mapper.StickNotesItemMapper;
import com.bt.ecommerce.primary.pojo.Item;
import com.bt.ecommerce.primary.pojo.StickyNotesItem;
import com.bt.ecommerce.primary.pojo.common.BasicParent;
import com.bt.ecommerce.utils.TextUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StickyNotesItemService extends _BaseService implements _BaseServiceImpl{
    @Override
    public String save(AbstractDto.Save saveDto) throws BadRequestException {
        StickyNotesItemDto.SaveStickyNotesItem saveStickyNotesItem = (StickyNotesItemDto.SaveStickyNotesItem) saveDto;
        StickyNotesItem StickyNotesItem = StickNotesItemMapper.MAPPER.mapToPojo(saveStickyNotesItem);
        stickyNotesItemRepository.save(StickyNotesItem);
        return StickyNotesItem.getUuid();
    }

    @Override
    public void update(String uuid, AbstractDto.Update updateDto) throws BadRequestException {
        StickyNotesItemDto.UpdateStickyNotesItem updateStickyNotesItem = (StickyNotesItemDto.UpdateStickyNotesItem) updateDto;
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        StickyNotesItem =  StickNotesItemMapper.MAPPER.mapToPojo(StickyNotesItem , updateStickyNotesItem);
        stickyNotesItemRepository.save(StickyNotesItem);
    }

    private StickyNotesItem findByUuid(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = stickyNotesItemRepository.findByUuid(uuid);
        if (StickyNotesItem == null) {
            throw new BadRequestException("ecommerce.common.message.record_not_exist");
        }
        return StickyNotesItem;
    }

    @Override
    public AbstractDto.Detail get(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        return StickNotesItemMapper.MAPPER.mapToStickyNotesItemDetailDto(StickyNotesItem);
    }

    @Override
    public DataTableResponsePacket list(Boolean deleted, Integer pageNumber, Integer pageSize, String search) {
        return null;
    }

    @Override
    public void activate(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        StickyNotesItem.setActive(true);
        StickyNotesItem.setModifiedAt(LocalDateTime.now());
        stickyNotesItemRepository.save(StickyNotesItem);
    }

    @Override
    public void inactivate(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        StickyNotesItem.setActive(false);
        StickyNotesItem.setModifiedAt(LocalDateTime.now());
        stickyNotesItemRepository.save(StickyNotesItem);
    }

    @Override
    public void delete(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        StickyNotesItem.setActive(false);
        StickyNotesItem.setDeleted(true);
        stickyNotesItemRepository.save(StickyNotesItem);
    }

    @Override
    public void revive(String uuid) throws BadRequestException {
        StickyNotesItem StickyNotesItem = findByUuid(uuid);
        StickyNotesItem.setDeleted(false);
        StickyNotesItem.setModifiedAt(LocalDateTime.now());
        stickyNotesItemRepository.save(StickyNotesItem);
    }

    @Override
    public List<KeyValueDto> listInKeyValue() throws BadRequestException {
        List<StickyNotesItem> StickyNotesItemList = stickyNotesItemRepository.findByActiveAndDeleted(true,false);
        return StickyNotesItemList.stream()
                .map(StickyNotesItem -> StickNotesItemMapper.MAPPER.mapToKeyPairDto(StickyNotesItem))
                .collect(Collectors.toList());
    }


    public List<StickyNotesItemDto.DetailStickyNotesItem> StickyNotesItemList(String data) {
        // Data >  Active | Inactive | Deleted | All
        List<StickyNotesItem> list = null;
        if (data.equals("Active")) {
            list = stickyNotesItemRepository.findByActiveAndDeleted(true, false);
        } else if (data.equals("Inactive")) {
            list = stickyNotesItemRepository.findByActiveAndDeleted(false, false);
        } else if (data.equals("Deleted")) {
            list = stickyNotesItemRepository.findByDeleted(true);
        } else {
            list = stickyNotesItemRepository.findAll();
        }
        return list.stream().map(StickNotesItemMapper.MAPPER::mapToStickyNotesItemDetailDto).toList();
    }
}
