package com.hades.whitelabel.repository.user;

import com.hades.whitelabel.model.user.BusinessRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessRoleRepository extends MongoRepository<BusinessRole, String> {

    @Query("{'_id': ?0}")
    BusinessRole findByRole(String role);
}
