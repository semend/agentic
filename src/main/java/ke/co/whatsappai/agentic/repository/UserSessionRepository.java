package ke.co.whatsappai.agentic.repository;

import ke.co.whatsappai.agentic.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    Optional<UserSession> findByTokenId(String tokenId);

    default void deactivateByJti(String jti) {
        findByTokenId(jti).ifPresent(session -> {
            session.setActive(false);
            save(session);
        });
    }
}
