package com.warehouse.warehouse_management.entity.option;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_option")
@IdClass(SystemOptionId.class)
@Getter
@Setter
@NoArgsConstructor
public class SystemOption {

    @Id
    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Id
    @Column(name = "value", nullable = false, length = 255)
    private String value;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

}