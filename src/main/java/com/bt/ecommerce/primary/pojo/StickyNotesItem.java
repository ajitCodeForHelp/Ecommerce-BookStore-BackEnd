package com.bt.ecommerce.primary.pojo;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document(value = "sticky_notes_item")
public class StickyNotesItem extends _BasicEntity{
    private String title;
}
