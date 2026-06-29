package com.hth4438.restaurant_management_backend.modules.menu.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.MenuItemType;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@SQLRestriction("deleted_at IS NULL")
public class MenuItem extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true)
    String itemName;
    String description;
    @Column(nullable = false, precision = 38, scale = 2)
    BigDecimal price;
    String imageUrl;
    @Column(nullable = false)
    String unit;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    MenuItemType type;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    MenuItemStatus status = MenuItemStatus.ARCHIVED;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    MenuCategory category;
}
