package com.hades.whitelabel.service;

import com.hades.whitelabel.dto.request.UserCreateRequest;
import com.hades.whitelabel.dto.user.UserDto;
import com.hades.whitelabel.mapper.user.UserMapper;
import com.hades.whitelabel.model.user.User;
import com.hades.whitelabel.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;

    private final UserMapper userMapper;

    public List<UserDto> list() {
        return userMapper.toUserDtoList(userRepository.findAllByDeletedFalse());
    }

    public UserDto create(UserCreateRequest createRequest) {
        User user = userMapper.toUser(createRequest);
//        user.setPassword(passwordEncoder.encode(createRequest.getPassword()));
        user = userRepository.save(user);

        return userMapper.toUserDto(user);
    }
}
