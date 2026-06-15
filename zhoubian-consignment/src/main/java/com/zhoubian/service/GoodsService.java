package com.zhoubian.service;

import com.zhoubian.dao.GoodsDao;
import com.zhoubian.entity.Category;
import com.zhoubian.entity.Goods;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class GoodsService {
    private final GoodsDao goodsDao = new GoodsDao();

    public List<Goods> listPendingGoods() throws SQLException {
        return goodsDao.findPending();
    }

    public List<Goods> listMyGoods(int userId) throws SQLException {
        return goodsDao.findBySeller(userId);
    }

    public Goods getGoods(int id) throws SQLException {
        return goodsDao.findById(id);
    }

    public void createPendingGoods(Goods goods) throws SQLException {
        validateCommon(goods);
        goodsDao.addPending(goods);
    }

    public void claimGoods(int goodsId, int sellerId, Goods goods) throws SQLException {
        validateCommon(goods);
        if (!goodsDao.claim(goodsId, sellerId, goods)) {
            throw new IllegalArgumentException("商品不存在或已经被认领。");
        }
    }

    public Goods buildGoodsFromForm(String title, String tagName, String ipName, String categoryId,
                                    String price, String commissionRate, String quality,
                                    String description, String image, String location) {
        Goods goods = new Goods();
        goods.setTitle(trim(title));
        goods.setTagName(trim(tagName));
        goods.setIpName(trim(ipName));
        goods.setQuality(trim(quality));
        goods.setDescription(trim(description));
        goods.setImage(trim(image));
        goods.setLocation(trim(location));
        goods.setCategory(toCategory(categoryId));
        goods.setPrice(toDecimal(price));
        goods.setCommissionRate(toDecimalOrDefault(commissionRate, "0.10"));
        return goods;
    }

    private void validateCommon(Goods goods) {
        if (goods == null) {
            throw new IllegalArgumentException("商品信息不能为空。");
        }
        if (isBlank(goods.getTitle())) {
            throw new IllegalArgumentException("品名不能为空。");
        }
        if (goods.getCategory() == null || goods.getCategory().getId() <= 0) {
            throw new IllegalArgumentException("请选择商品分类。");
        }
        if (goods.getPrice() == null || goods.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("价格必须大于 0。");
        }
        if (isBlank(goods.getLocation())) {
            throw new IllegalArgumentException("货架区不能为空。");
        }
    }

    private Category toCategory(String value) {
        int id = toInt(value);
        if (id <= 0) {
            return null;
        }
        Category category = new Category();
        category.setId(id);
        return category;
    }

    private BigDecimal toDecimal(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("价格格式不正确。");
        }
    }

    private BigDecimal toDecimalOrDefault(String value, String defaultValue) {
        return isBlank(value) ? new BigDecimal(defaultValue) : toDecimal(value);
    }

    private int toInt(String value) {
        if (isBlank(value)) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
