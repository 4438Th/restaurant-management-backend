package com.hth4438.restaurant_management_backend.core.config;

import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HibernateFilterAspect {
    EntityManager entityManager;

    @Before("execution(* com.hth4438.restaurant_management_backend..repository..*.*(..)) " +
            "&& !within(com.hth4438.restaurant_management_backend.core.seeding..*) " +
            "&& !execution(* com.hth4438.restaurant_management_backend..repository..*Trash*(..)) " +
            "&& !execution(* com.hth4438.restaurant_management_backend..repository..*IncludeDeleted*(..))")
    public void enableDeletedFilter() {
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("excludeDeletedUserFilter");
        session.enableFilter("excludeDeletedMenuCategoryFilter");
        session.enableFilter("excludeDeletedDishFilter");
        session.enableFilter("excludeDeletedTableFilter");
    }
}
