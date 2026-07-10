package com.bt.ecommerce.primary.mapper;

import com.bt.ecommerce.bean.KeyValueDto;
import com.bt.ecommerce.primary.dto.PublisherDto;
import com.bt.ecommerce.primary.dto.StickyNotesItemDto;
import com.bt.ecommerce.primary.pojo.Publisher;
import com.bt.ecommerce.primary.pojo.StickyNotesItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface StickNotesItemMapper {
    StickNotesItemMapper MAPPER = Mappers.getMapper(StickNotesItemMapper.class);

    StickyNotesItem mapToPojo(StickyNotesItemDto.SaveStickyNotesItem saveStickyNotesItem);

    StickyNotesItem mapToPojo(@MappingTarget StickyNotesItem saveStickyNotesItem, StickyNotesItemDto.UpdateStickyNotesItem update);
    StickyNotesItemDto.DetailStickyNotesItem mapToStickyNotesItemDetailDto(StickyNotesItem saveStickyNotesItem);

    @Mapping(expression = "java(saveStickyNotesItem.getUuid())", target = "key")
    @Mapping(expression = "java(saveStickyNotesItem.getUuid())", target = "value")
    @Mapping(expression = "java(saveStickyNotesItem.getTitle())", target = "label")
    KeyValueDto mapToKeyPairDto(StickyNotesItem saveStickyNotesItem);
}
