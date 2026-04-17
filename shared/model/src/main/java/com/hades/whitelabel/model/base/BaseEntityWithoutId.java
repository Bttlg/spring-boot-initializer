package com.hades.whitelabel.model.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hades.whitelabel.date.GlobalDateFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;

@Document
@Data
@FieldNameConstants
@NoArgsConstructor
public class BaseEntityWithoutId implements Serializable {
    @CreatedDate
    private LocalDateTime createdDate;

    @LastModifiedDate
    private LocalDateTime modifiedDate;

    @JsonIgnore
    private boolean deleted;

    @Transient
    public String getCreatedDateText() {
        if (createdDate == null)
            return null;
        else
            return GlobalDateFormat.DATE_TIME.format(createdDate);
    }
}
