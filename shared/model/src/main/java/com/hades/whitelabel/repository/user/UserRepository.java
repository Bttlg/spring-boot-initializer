package com.hades.whitelabel.repository.user;

import com.hades.whitelabel.model.user.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    @Query("{'email': ?0, 'deleted': false}")
    User findOneByEmail(String email);

    @Query("{'deleted': false}")
    List<User> findAllByDeletedFalse();
}
