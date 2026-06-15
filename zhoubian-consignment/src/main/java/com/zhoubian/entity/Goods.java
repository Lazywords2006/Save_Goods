package com.zhoubian.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Goods {
    private int id;
    private String title;
    private String tagName;
    private String ipName;
    private Category category;
    private User seller;
    private BigDecimal price;
    private BigDecimal commissionRate;
    private String quality;
    private String description;
    private String image;
    private String location;
    private int status;
    private Timestamp intakeTime;
    private Timestamp claimTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getIpName() {
        return ipName;
    }

    public void setIpName(String ipName) {
        this.ipName = ipName;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    public String getQuality() {
        return quality;
    }

    public void setQuality(String quality) {
        this.quality = quality;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Timestamp getIntakeTime() {
        return intakeTime;
    }

    public void setIntakeTime(Timestamp intakeTime) {
        this.intakeTime = intakeTime;
    }

    public Timestamp getClaimTime() {
        return claimTime;
    }

    public void setClaimTime(Timestamp claimTime) {
        this.claimTime = claimTime;
    }

    public String getStatusText() {
        switch (status) {
            case 0:
                return "待认领";
            case 1:
                return "在售";
            case 2:
                return "已售";
            case 3:
                return "已下架";
            case 4:
                return "已退回";
            default:
                return "未知";
        }
    }
}
