package cn.edu.xmu.javaee.restfulserverjpa.util;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.restfulserverjpa.controller.dto.ProductDto;
import cn.edu.xmu.javaee.restfulserverjpa.controller.vo.CustomerProductVo;
import cn.edu.xmu.javaee.restfulserverjpa.controller.vo.OnSaleVo;
import cn.edu.xmu.javaee.restfulserverjpa.controller.vo.ProductVo;
import cn.edu.xmu.javaee.restfulserverjpa.dao.bo.OnSale;
import cn.edu.xmu.javaee.restfulserverjpa.dao.bo.Product;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.join.po.JoinOnSalePo;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.join.po.JoinProductPo;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.OnSalePo;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;

import java.util.Objects;
import java.util.stream.Collectors;

public class CloneFactory {

    public static OnSale copy(OnSale target, OnSalePo source) {
        target = OnSale.builder().id(source.getId()).beginTime(source.getBeginTime()).endTime(source.getEndTime()).price(source.getPrice()).quantity(source.getQuantity())
                .maxQuantity(source.getMaxQuantity()).creatorId(source.getCreatorId()).creatorName(source.getCreatorName()).
                modifierId(source.getModifierId()).modifierName(source.getModifierName())
                .gmtCreate(source.getGmtCreate()).gmtModified(source.getGmtModified()).build();
        return target;
    }

    public static OnSale copy(OnSale target, JoinOnSalePo source) {
        target = OnSale.builder().id(source.getId()).beginTime(source.getBeginTime()).endTime(source.getEndTime()).price(source.getPrice()).quantity(source.getQuantity())
                .maxQuantity(source.getMaxQuantity()).creatorId(source.getCreatorId()).creatorName(source.getCreatorName()).
                modifierId(source.getModifierId()).modifierName(source.getModifierName())
                .gmtCreate(source.getGmtCreate()).gmtModified(source.getGmtModified()).build();
        return target;
    }

    public static Product copy(Product target, ProductPo source){
        target = Product.builder().id(source.getId()).name(source.getName()).barcode(source.getBarcode()).originalPrice(source.getOriginalPrice()).originPlace(source.getOriginPlace())
                .skuSn(source.getSkuSn()).weight(source.getWeight()).unit(source.getUnit()).commissionRatio(source.getCommissionRatio()).freeThreshold(source.getFreeThreshold())
                .creatorId(source.getCreatorId()).creatorName(source.getCreatorName()).
                modifierId(source.getModifierId()).modifierName(source.getModifierName()).gmtCreate(source.getGmtCreate()).gmtModified(source.getGmtModified()).shopId(source.getShopId()).build();
        return target;
    }

    public static Product copy(Product target, JoinProductPo source){
        target = Product.builder().id(source.getId()).name(source.getName()).barcode(source.getBarcode()).originalPrice(source.getOriginalPrice()).originPlace(source.getOriginPlace())
                .skuSn(source.getSkuSn()).weight(source.getWeight()).unit(source.getUnit()).commissionRatio(source.getCommissionRatio()).freeThreshold(source.getFreeThreshold())
                .creatorId(source.getCreatorId()).creatorName(source.getCreatorName()).
                modifierId(source.getModifierId()).modifierName(source.getModifierName()).gmtCreate(source.getGmtCreate()).gmtModified(source.getGmtModified()).shopId(source.getShopId()).build();
        Long id = target.getId();
        target.setOnSaleList(source.getOnSaleList().stream().map(o->CloneFactory.copy(new OnSale(), o)).collect(Collectors.toList()));
        target.setOtherProduct(source.getOtherProduct().stream().filter(o->!(o.getId().equals(id))).map(o -> CloneFactory.copy(new Product(), o)).collect(Collectors.toList()));
        return target;
    }

    public static ProductPo copy(ProductPo target, Product source){
        target.setId(source.getId());
        target.setShopId(source.getShopId());
        target.setName(source.getName());
        target.setBarcode(source.getBarcode());
        target.setOriginalPrice(source.getOriginalPrice());
        target.setUnit(source.getUnit());
        target.setCommissionRatio(source.getCommissionRatio());
        target.setWeight(source.getWeight());
        target.setFreeThreshold(source.getFreeThreshold());
        target.setSkuSn(source.getSkuSn());
        target.setStatus(source.getStatus());
        target.setOriginPlace(source.getOriginPlace());
        target.setCreatorId(source.getCreatorId());
        target.setCreatorName(source.getCreatorName());
        target.setModifierId(source.getModifierId());
        target.setModifierName(source.getModifierName());
        target.setGmtModified(source.getGmtModified());
        target.setGmtCreate(source.getGmtCreate());
        return  target;
    }

    public static CustomerProductVo copy(CustomerProductVo target, Product source){
            target = CustomerProductVo.builder().id(source.getId()).skuSn(source.getSkuSn()).name(source.getName()).unit(source.getUnit()).originalPrice(source.getOriginalPrice()).barcode(source.getBarcode())
            .weight(source.getWeight()).originPlace(source.getOriginPlace()).shopId(source.getShopId()).build();
        if (Objects.nonNull(source.getOnSaleList())){
            OnSale onSale = source.getOnSaleList().get(0);
            target.setPrice(onSale.getPrice());
            target.setQuantity(onSale.getQuantity());
            target.setMaxQuantity(onSale.getMaxQuantity());
        }

        if (Objects.nonNull(source.getOtherProduct())) {
            target.setOtherProduct(source.getOtherProduct().stream().map(o -> CloneFactory.copy(new CustomerProductVo(), o)).collect(Collectors.toList()));
        }
        return target;
    }

    public static ProductVo copy(ProductVo target, Product source){
        target = ProductVo.builder().id(source.getId()).skuSn(source.getSkuSn()).name(source.getName()).unit(source.getUnit()).originalPrice(source.getOriginalPrice()).barcode(source.getBarcode())
                .weight(source.getWeight()).originPlace(source.getOriginPlace()).creator(IdNameTypeVo.builder().id(source.getCreatorId()).name(source.getCreatorName()).build()).modifier(IdNameTypeVo.builder().id(source.getModifierId()).name(source.getModifierName()).build())
                .gmtCreate(source.getGmtCreate()).gmtModified(source.getGmtModified()).shopId(source.getShopId()).build();
        if (Objects.nonNull(source.getOnSaleList())) {
            target.setOnsaleList(source.getOnSaleList().stream().map(o -> CloneFactory.copy(new OnSaleVo(), o)).collect(Collectors.toList()));
        }
        if (Objects.nonNull(source.getOtherProduct())) {
            target.setOtherProduct(source.getOtherProduct().stream().map(o -> CloneFactory.copy(new CustomerProductVo(), o)).collect(Collectors.toList()));
        }
        return target;
    }

    public static OnSaleVo copy(OnSaleVo target, OnSale source){
        target = OnSaleVo.builder().id(source.getId()).beginTime(source.getBeginTime()).endTime(source.getEndTime()).price(source.getPrice()).quantity(source.getQuantity()).maxQuantity(source.getMaxQuantity())
                .creator(IdNameTypeVo.builder().id(source.getCreatorId()).name(source.getCreatorName()).build()).modifier(IdNameTypeVo.builder().id(source.getModifierId()).name(source.getModifierName()).build()).gmtModified(source.getGmtModified()).gmtCreate(source.getGmtCreate()).build();
        return target;
    }

    public static Product copy(Product target, ProductDto source){
        target=Product.builder().name(source.getName()).barcode(source.getBarcode()).unit(source.getUnit()).originalPrice(source.getOriginalPrice()).originPlace(source.getOriginPlace()).weight(source.getWeight()).build();
        return target;
    }
}
