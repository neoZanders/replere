package io.github.neoZanders.replere.feature.auth.refreshtoken;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository
    extends JpaRepository<
        io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken, UUID> {

  Optional<io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken> findByTokenHash(
      String tokenHash);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
            SELECT rt
            FROM RefreshToken rt
            JOIN FETCH rt.user
            WHERE rt.tokenHash = :tokenHash
            """)
  Optional<io.github.neoZanders.replere.feature.auth.refreshtoken.RefreshToken>
      findByTokenHashWithUserForUpdate(@Param("tokenHash") String tokenHash);

  @Modifying
  @Query(
      """
            UPDATE RefreshToken rt
            SET rt.revokedAt = :now
            WHERE rt.user.id = :userId
              AND rt.revokedAt IS NULL
            """)
  void revokeAllByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
}
