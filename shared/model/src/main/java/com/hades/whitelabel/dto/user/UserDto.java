package com.hades.whitelabel.dto.user;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String id;
    private String email;
    private boolean emailVerified;
    private LocalDateTime createdDate;
    private LocalDateTime modifiedDate;
}
