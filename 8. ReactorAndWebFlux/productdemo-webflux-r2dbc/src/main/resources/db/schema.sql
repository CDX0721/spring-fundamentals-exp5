-- Schema for the product demo. The production database is normally initialized
-- from conf/mysql/sql/product.sql. This file documents the exact three-table model.
CREATE TABLE IF NOT EXISTS `goods_product` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `shop_id` int unsigned DEFAULT NULL,
  `category_id` int unsigned DEFAULT '0',
  `template_id` int unsigned DEFAULT '0',
  `name` varchar(128) DEFAULT NULL,
  `original_price` int unsigned DEFAULT NULL,
  `weight` int unsigned DEFAULT '1',
  `barcode` varchar(128) DEFAULT NULL,
  `unit` varchar(64) DEFAULT '件',
  `origin_place` varchar(128) DEFAULT NULL COMMENT '产地',
  `creator` varchar(128) DEFAULT NULL,
  `modifier` varchar(128) DEFAULT NULL,
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  `status` tinyint DEFAULT '0',
  `commission_ratio` int DEFAULT NULL,
  `shop_logistic_id` int unsigned DEFAULT NULL,
  `free_threshold` int NOT NULL DEFAULT '0' COMMENT '免邮门槛',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品';

CREATE TABLE IF NOT EXISTS `goods_onsale` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `shop_id` int unsigned DEFAULT NULL,
  `product_id` int unsigned DEFAULT NULL,
  `price` int unsigned DEFAULT NULL,
  `begin_time` timestamp NULL DEFAULT NULL,
  `end_time` timestamp NULL DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  `type` tinyint DEFAULT NULL,
  `creator` varchar(128) DEFAULT NULL,
  `modifier` varchar(128) DEFAULT NULL,
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  `max_quantity` int DEFAULT '50',
  `invalid` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `goods_onsale_goods_product_id_fk` (`product_id`),
  CONSTRAINT `goods_onsale_goods_product_id_fk` FOREIGN KEY (`product_id`) REFERENCES `goods_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='价格与数量';

CREATE TABLE IF NOT EXISTS `goods_goods` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `product_id` int unsigned NOT NULL,
  `relate_product_id` int unsigned NOT NULL,
  `creator` varchar(128) DEFAULT NULL,
  `gmt_create` timestamp NULL DEFAULT NULL,
  `modifier` varchar(128) DEFAULT NULL,
  `gmt_modified` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `goods_goods_goods_product_id_fk` (`product_id`),
  KEY `goods_goods_goods_product_id_fk_2` (`relate_product_id`),
  CONSTRAINT `goods_goods_goods_product_id_fk` FOREIGN KEY (`product_id`) REFERENCES `goods_product` (`id`),
  CONSTRAINT `goods_goods_goods_product_id_fk_2` FOREIGN KEY (`relate_product_id`) REFERENCES `goods_product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品集合';