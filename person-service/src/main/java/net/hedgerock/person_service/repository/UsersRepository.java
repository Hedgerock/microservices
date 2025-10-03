package net.hedgerock.person_service.repository;

import net.hedgerock.person_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UsersRepository extends JpaRepository<User, UUID> {


}
