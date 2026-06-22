package com.zhoubian.service;

import com.zhoubian.entity.Goods;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 只覆盖不依赖数据库的校验/解析逻辑：
 * 非法输入会在 validateCommon（DB 调用之前）抛出，因此无需真实数据库即可断言。
 */
class GoodsServiceTest {

    private final GoodsService service = new GoodsService();

    @Test
    @DisplayName("表单构建：去空格、解析分类、默认佣金 0.10")
    void buildGoodsFromFormTrimsAndDefaults() {
        Goods goods = service.buildGoodsFromForm(
                "  手办  ", "  小明  ", "  原神  ", "2",
                "199.00", null, "全新", "描述", null, "  A架-2层  ");

        assertEquals("手办", goods.getTitle());
        assertEquals("小明", goods.getTagName());
        assertEquals("原神", goods.getIpName());
        assertEquals("A架-2层", goods.getLocation());
        assertEquals(2, goods.getCategory().getId());
        assertEquals(0, new BigDecimal("199.00").compareTo(goods.getPrice()));
        assertEquals(0, new BigDecimal("0.10").compareTo(goods.getCommissionRate()));
    }

    @Test
    @DisplayName("表单构建：价格非数字时抛参数异常")
    void buildGoodsFromFormRejectsBadPrice() {
        assertThrows(IllegalArgumentException.class, () -> service.buildGoodsFromForm(
                "标题", null, null, "1", "abc", null, null, null, null, null));
    }

    @Test
    @DisplayName("发布校验：品名为空被拒")
    void publishRejectsBlankTitle() {
        Goods goods = service.buildGoodsFromForm(
                "   ", null, null, "1", "10", null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.publishGoods(goods, 1));
    }

    @Test
    @DisplayName("发布校验：未选分类被拒")
    void publishRejectsMissingCategory() {
        Goods goods = service.buildGoodsFromForm(
                "标题", null, null, "0", "10", null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.publishGoods(goods, 1));
    }

    @Test
    @DisplayName("发布校验：价格非正被拒")
    void publishRejectsNonPositivePrice() {
        Goods goods = service.buildGoodsFromForm(
                "标题", null, null, "1", "0", null, null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.publishGoods(goods, 1));
    }
}
