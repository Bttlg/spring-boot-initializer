package com.hades.whitelabel.model.user;

import com.hades.whitelabel.model.base.BaseEntity;
import lombok.*;
import lombok.experimental.FieldNameConstants;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class User extends BaseEntity {
    private String email;
    private String password;
    private boolean emailVerified;
    private String firstName;
    private String lastName;

    private boolean active;

    @Builder.Default
    private String role = "CUSTOMER";
}
