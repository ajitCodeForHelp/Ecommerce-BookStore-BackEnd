package com.bt.ecommerce.primary.repository;

import com.bt.ecommerce.primary.pojo.Publisher;
import com.bt.ecommerce.primary.pojo.StickyNotesItem;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StickyNotesItemRepository extends MongoRepository<StickyNotesItem, ObjectId> {
    StickyNotesItem findByUuid(String uuid);

    List<StickyNotesItem> findByActiveAndDeleted(boolean active, boolean deleted);

    List<StickyNotesItem> findByDeleted(boolean deleted);
}
