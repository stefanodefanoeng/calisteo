package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.AuthRefreshSession;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthRefreshSessionRepository extends JpaRepository<AuthRefreshSession, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthRefreshSession s where s.id = :id")
    Optional<AuthRefreshSession> findByIdForUpdate(@Param("id") String id);

    List<AuthRefreshSession> findByUtenteIdAndRevokedFalse(Long utenteId);

    @Modifying
    @Query("update AuthRefreshSession s set s.revoked = true where s.utenteId = :utenteId and s.revoked = false")
    int revokeAllByUtenteId(@Param("utenteId") Long utenteId);

    @Modifying
    @Query("delete from AuthRefreshSession s where s.utenteId = :utenteId")
    int deleteAllByUtenteId(@Param("utenteId") Long utenteId);
}
