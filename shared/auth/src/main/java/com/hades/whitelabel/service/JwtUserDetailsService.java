package com.hades.whitelabel.service;

import com.hades.whitelabel.exception.MessageException;
import com.hades.whitelabel.exception.auth.BusinessRoleException;
import com.hades.whitelabel.exception.auth.UserException;
import com.hades.whitelabel.model.user.BusinessRole;
import com.hades.whitelabel.model.user.enums.ApplicationRole;
import com.hades.whitelabel.repository.user.BusinessRoleRepository;
import com.hades.whitelabel.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service("jwtUserDetailsService")
@RequiredArgsConstructor
public class JwtUserDetailsService implements UserDetailsService {
    final private UserRepository userRepository;
    final private BusinessRoleRepository businessRoleRepository;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws AuthenticationException {
        try {
            com.hades.whitelabel.model.user.User user = userRepository.findOneByEmail(username);
            if (ObjectUtils.isEmpty(user))
                throw new UsernameNotFoundException("User not found.");

            if (!user.isActive())
                throw new DisabledException("User is disabled.");

            if (ObjectUtils.isEmpty(user.getRole()))
                throw new BusinessRoleException("User role empty.");

            BusinessRole businessRole = businessRoleRepository.findByRole(user.getRole());
            // log.debug("businessRole -> " + businessRole);
            if (!ObjectUtils.isEmpty(businessRole)) {
                List<ApplicationRole> userRoles = businessRole.getRoles().stream()
                        .filter(Objects::nonNull)
                        .toList();

                List<GrantedAuthority> authorities = userRoles.stream()
                        .filter(Objects::nonNull)
                        .map(r -> new SimpleGrantedAuthority(r.getValue()))
                        .collect(Collectors.toList());

                return new User(
                        username,
                        "",
                        user.isActive(),
                        true,
                        true,
                        true,
                        authorities);
            } else
                throw new BusinessRoleException("User role is empty.");
        } catch (UserException | BusinessRoleException e) {
            throw new MessageException(e.getMessage());
        }
    }
}
