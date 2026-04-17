package com.hades.whitelabel.model.user;

import com.hades.whitelabel.model.user.enums.ApplicationRole;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Document
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessRole implements Serializable {

    public static final String CUSTOMER = "CUSTOMER";

    @Id
    @NonNull
    private String role;
    private String name;
    private List<String> applicationRoles;

    @Transient
    public String getKey() {
        return this.role;
    }

    public List<ApplicationRole> getRoles() {
        if (ObjectUtils.isEmpty(applicationRoles)) {
            return List.of();
        }

        return applicationRoles.stream()
                .map(ApplicationRole::fromString)
                .collect(Collectors.toList());
    }
}
