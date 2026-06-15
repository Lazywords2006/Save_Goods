package com.zhoubian.service;

import com.zhoubian.dao.CategoryDao;
import com.zhoubian.dao.GoodsDao;
import com.zhoubian.entity.Category;
import com.zhoubian.entity.Goods;

import java.sql.SQLException;
import java.util.List;

public class CatalogService {
    private final CategoryDao categoryDao = new CategoryDao();
    private final GoodsDao goodsDao = new GoodsDao();

    public List<Category> listCategories() throws SQLException {
        return categoryDao.findAll();
    }

    public List<Goods> listOnSaleGoods(String keyword, int categoryId) throws SQLException {
        return goodsDao.findOnSale(keyword, categoryId);
    }

    public Goods getGoods(int id) throws SQLException {
        return goodsDao.findById(id);
    }
}
