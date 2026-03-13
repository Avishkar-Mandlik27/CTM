package com.snowCool.service;

import java.util.List;

import com.snowCool.model.GoodsItems;

public interface GoodsItemsService {
    GoodsItems createGoodsItem(GoodsItems item);
    GoodsItems getGoodsItem(int id);
    List<GoodsItems> getAllGoodsItems();
    GoodsItems updateGoodsItem(int id, GoodsItems item);
    void deleteGoodsItem(int id);
}
