package com.hades.whitelabel.model.base;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@FieldNameConstants
public class BaseEntity extends BaseEntityWithoutId {
    @Id
    private String id;

    @Transient
    public String getKey() {
        return id;
    }
}
