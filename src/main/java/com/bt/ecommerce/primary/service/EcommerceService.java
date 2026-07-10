package com.bt.ecommerce.primary.service;

import com.bt.ecommerce.primary.bean.EcommerceBean;
import com.bt.ecommerce.primary.mapper.EcommerceMapper;
import com.bt.ecommerce.primary.pojo.Category;
import com.bt.ecommerce.primary.pojo.EcommerceJson;
import com.bt.ecommerce.primary.pojo.Item;
import com.bt.ecommerce.utils.Const;
import com.bt.ecommerce.utils.ProjectConst;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class EcommerceService extends _BaseService {

    public EcommerceBean.HomepageData getHomepageData() {
        EcommerceJson ecommerceJson = ecommerceJsonRepository.findByKey(ProjectConst.HOMEPAGE_DATA);
        if (ecommerceJson == null) return null;
        Type type = new TypeToken<EcommerceBean.HomepageData>() {
        }.getType();
        EcommerceBean.HomepageData homepageData = new Gson().fromJson(ecommerceJson.getValue(), type);
        return homepageData;
    }


    public EcommerceBean.HomepageData getHomepageDataForInventoryApp() {
        EcommerceJson ecommerceJson = ecommerceJsonRepository.findByKey(ProjectConst.HOMEPAGE_DATA);
        if (ecommerceJson == null) return null;
        Type type = new TypeToken<EcommerceBean.HomepageData>() {
        }.getType();
        EcommerceBean.HomepageData homepageData = new Gson().fromJson(ecommerceJson.getValue(), type);
        return homepageData;
    }

    public EcommerceBean.EcommerceCategory getCategoryItemDetails(String categoryUuid) {
        Category category = categoryRepository.findByUuid(categoryUuid);
        EcommerceJson ecommerceJson = ecommerceJsonRepository.findByKey(category.getUuid());
        if (ecommerceJson == null) return null;
        Type type = new TypeToken<EcommerceBean.EcommerceCategory>() {
        }.getType();
        return new Gson().fromJson(ecommerceJson.getValue(), type);
    }
    public EcommerceBean.EcommerceCategory getStickyNotesCategoryItemDetails(String categoryUuid) {
        Category category = categoryRepository.findByUuid(categoryUuid);
        EcommerceBean.EcommerceCategory categoryDetail = new EcommerceBean.EcommerceCategory();
        categoryDetail.setDisplayCategory(category.getDisplayCategory());
        categoryDetail.setCategoryIconUrl(category.getCategoryIconUrl());
        List<Item> stickyNotesCategoryItem = itemRepository.findByCategoryId(category.getId());
        List<EcommerceBean.EcommerceCategoryItem> ecommerceCategoryItems  = new ArrayList<>();
        for(Item item : stickyNotesCategoryItem){
            EcommerceBean.EcommerceCategoryItem ecommerceCategoryItem = EcommerceMapper.MAPPER.mapToEcommerceCategoryItem(item);
            ecommerceCategoryItems.add(ecommerceCategoryItem);
        }
        categoryDetail.setDisplayCategoryItemList(ecommerceCategoryItems);
        categoryDetail.setTitle(category.getTitle());
        categoryDetail.setUuid(category.getUuid());
        return categoryDetail;
    }

    public EcommerceBean.ContactAndSocial contactAndSocialDetail() {
        EcommerceBean.ContactAndSocial contactAndSocial = new EcommerceBean.ContactAndSocial();
        contactAndSocial.setSupportEmail(Const.SystemSetting.SupportEmail);
        contactAndSocial.setSupportContactNo(Const.SystemSetting.SupportContactNo);
        contactAndSocial.setCompanyAddress(Const.SystemSetting.companyAddress);
        contactAndSocial.setHeaderAlertLine(Const.SystemSetting.HeaderAlertLine);
        contactAndSocial.setInstagramUrl(Const.SystemSetting.instagramUrl);
        contactAndSocial.setFacebookUrl(Const.SystemSetting.facebookUrl);
        contactAndSocial.setYoutubeUrl(Const.SystemSetting.youtubeUrl);
        contactAndSocial.setTwitterUrl(Const.SystemSetting.twitterUrl);
        contactAndSocial.setTelegramUrl(Const.SystemSetting.telegramUrl);
        return contactAndSocial;
    }


}