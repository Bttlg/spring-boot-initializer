package com.hades.whitelabel.apis;

import com.hades.whitelabel.dto.request.UserCreateRequest;
import com.hades.whitelabel.dto.user.UserDto;
import com.hades.whitelabel.service.user.MUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/user")
@RequiredArgsConstructor
public class ManageUserController {
    private final MUserService userService;

    @GetMapping("list")
    public ResponseEntity<List<UserDto>> list() {
        return ResponseEntity.ok(userService.list());
    }

    @PostMapping("create")
    public ResponseEntity<UserDto> create(
            @Valid @RequestBody UserCreateRequest createRequest) {
        return ResponseEntity.ok(userService.create(createRequest));
    }
}
