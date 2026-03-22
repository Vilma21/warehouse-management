package com.warehouse.warehouse_management.entity.option;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SystemOptionId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;
    private String value;
}
