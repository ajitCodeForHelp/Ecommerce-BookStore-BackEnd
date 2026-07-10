package com.bt.ecommerce.primary.repository;

import com.bt.ecommerce.primary.pojo.Item;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ItemRepository extends MongoRepository<Item, ObjectId> {

    Item findByUuid(String uuid);

    @Query(value = "" +
            "{" +
            "  '_uuid'  : { '$in' : ?0 }," +
            "}")
    List<Item> findByUuids(List<String> itemUuids);

//    @Query(value = "" +
//            "{" +
//            "  'parentCategoryIds'  : { '$in' : [?0] }," +
//            "}")
//    List<Item> findByCategoryId(ObjectId categoryId);

//    @Query(value = "{" +
//            "  '$or' : [" +
//            "    { 'parentCategoryIds' : { '$in' : [?0] } }," +
//            "    { 'subCategoryIds'    : { '$in' : [?0] } }" +
//            "  ]" +
//            "}")
//    List<Item> findByCategoryId(ObjectId categoryId);


    @Query(value = "{ " +
            "   $and : [" +
            "       { 'active'  : true }," +
            "       { 'deleted' : false }," +
            "       { $or : [ " +
            "           { 'parentCategoryIds' : { '$in' : [?0] } }," +
            "           { 'subCategoryIds'    : { '$in' : [?0] } }" +
            "        ] }" +
            "   ]" +
            "}"
    )
    List<Item> findByCategoryId(ObjectId categoryId);


    @Query(value = "{ " +
            "'active': true, " +
            "'deleted': false, " +
            "'parentCategoryIds': { '$in': [?0] }" +
            "}")
    List<Item> findByParentCategoryId(ObjectId parentCategoryId);


    @Query(value = "{ " +
            "'active': true, " +
            "'deleted': false, " +
            "'subCategoryIds': { '$in': [?0] }" +
            "}")
    List<Item> findBySubCategoryId(ObjectId subCategoryId);



    @Query(value = "" +
            "{" +
            "  'active'  : { '$eq' : true }," +
            "  'deleted' : { '$eq' : false }," +
            "}")
    List<Item> findByActiveAndDeleted();

    @Query(value = "{" +
            "  'active'  : { '$eq' : ?0 }," +
            "  'deleted' : { '$eq' : ?1 }" +
            "}", sort = "{ 'createdAt' : -1 }")
    List<Item> findByActiveAndDeleted(boolean active, boolean deleted);

    @Query(value = "{" +
            "  'deleted' : { '$eq' : ?0 }" +
            "}", sort = "{ 'createdAt' : -1 }")
    List<Item> findByDeleted(boolean deleted);

    @Query(value = "" +
            "{" +
            "  'active'  : { '$eq' : true }," +
            "  'deleted' : { '$eq' : false }," +
            "  'parentCategoryId' : { '$eq' : ?0 }," +
            "}")
    List<Item> getCategoryList(ObjectId parentCategoryId);

    @Query(value = "{ " +
            "   $and : [" +
            "       { deleted    : { $eq : ?0} }," +
            "       { $or : [ " +
            "           { title : { $regularExpression : { pattern : ?1, options : 'i'} } }" +
            "        ] }" +
            "   ]" +
            "}"
    )
    Page<Item> findByDeleted(boolean deleted, String search, Pageable pageable);

//    @Query(value = "" +
//            "{" +
//            "  'active' : { '$eq' : true }," +
//            "  'title'  : { $regularExpression : { pattern : ?0, options : 'i'} } " +
//            "}")
//    List<Item> findByTitle(String search, Pageable pageable);

//    @Query(value = "" +
//            "{" +
//            "  '$and' : [" +
//            "    { 'active' : { '$eq' : true } }," +
//            "    { '$or' : [" +
//            "      { 'title' : { '$regularExpression' : { 'pattern' : ?0, 'options' : 'i' } } }," +
//            "      { 'description' : { '$regularExpression' : { 'pattern' : ?0, 'options' : 'i' } } }" +
//            "    ] }" +
//            "  ]" +
//            "}")
//    List<Item> findByTitle(String search, Pageable pageable);

    @Query(value = "{" +
            "  '$and': [" +
            "    { 'active': true }," +
            "    { '$or': [" +
            "      { 'title': { '$regex': ?0, '$options': 'i' } }," +
            "      { 'description': { '$regex': ?0, '$options': 'i' } }," +
//            "      { 'otherDataJson': { '$regex': '\"author\"\\s*:\\s*\"' + ?0 + '\"', '$options': 'i' } }" +
            "      { 'otherDataJson': { '$regex': ?0, '$options': 'i' } }," +

            "    ] }" +
            "  ]" +
            "}")
    List<Item> findByTitle(String search, Pageable pageable);






    List<Item> findByPublisherId(ObjectId publisherId);

}
