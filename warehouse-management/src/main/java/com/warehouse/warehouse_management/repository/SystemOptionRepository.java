package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.option.SystemOption;
import com.warehouse.warehouse_management.entity.option.SystemOptionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemOptionRepository extends JpaRepository<SystemOption, SystemOptionId> {
    List<SystemOption> findByCodeAndActiveTrue(String code);
}