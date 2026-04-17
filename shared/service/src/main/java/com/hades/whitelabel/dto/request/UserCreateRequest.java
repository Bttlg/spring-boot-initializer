package com.hades.whitelabel.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequest {
    @NotEmpty(message = "email шаардлагатай.")
    private String email;
    @NotEmpty(message = "password шаардлагатай.")
    private String password;
    private String firstName;
    private String lastName;
}
