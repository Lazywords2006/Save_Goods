package com.zhoubian.service;

import com.zhoubian.dao.CategoryDao;
import com.zhoubian.entity.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    private final CategoryDao categoryDao = new CategoryDao();

    public List<Category> listCategories() throws SQLException {
        return categoryDao.findAll();
    }

    public Category getCategory(String id) throws SQLException {
        int categoryId = parseId(id);
        return categoryDao.findById(categoryId);
    }

    public void addCategory(String name, String sortOrder) throws SQLException {
        Category category = buildCategory(0, name, sortOrder);
        ensureNameAvailable(category);
        categoryDao.add(category);
    }

    public void updateCategory(String id, String name, String sortOrder) throws SQLException {
        Category category = buildCategory(parseId(id), name, sortOrder);
        if (category.getId() <= 0 || categoryDao.findById(category.getId()) == null) {
            throw new IllegalArgumentException("分类不存在。");
        }
        ensureNameAvailable(category);
        categoryDao.update(category);
    }

    public void deleteCategory(String id) throws SQLException {
        int categoryId = parseId(id);
        if (categoryDao.findById(categoryId) == null) {
            throw new IllegalArgumentException("分类不存在。");
        }
        if (categoryDao.countGoods(categoryId) > 0) {
            throw new IllegalArgumentException("该分类下已有商品，不能删除。");
        }
        categoryDao.delete(categoryId);
    }

    private void ensureNameAvailable(Category category) throws SQLException {
        Category exists = categoryDao.findByName(category.getName());
        if (exists != null && exists.getId() != category.getId()) {
            throw new IllegalArgumentException("分类名称已存在。");
        }
    }

    private Category buildCategory(int id, String name, String sortOrder) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("分类名称不能为空。");
        }
        Category category = new Category();
        category.setId(id);
        category.setName(name.trim());
        category.setSortOrder(parseSortOrder(sortOrder));
        return category;
    }

    private int parseId(String value) {
        try {
            int id = value == null ? 0 : Integer.parseInt(value.trim());
            if (id <= 0) {
                throw new IllegalArgumentException("分类不存在。");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("分类不存在。");
        }
    }

    private int parseSortOrder(String value) {
        try {
            return value == null || value.trim().isEmpty() ? 0 : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("排序号必须是整数。");
        }
    }
}
