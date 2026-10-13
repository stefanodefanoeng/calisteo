package it.sdf.calisteo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "auth_refresh_sessions")
public class AuthRefreshSession {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private Long utenteId;

    @Column(nullable = false, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked;

    @Column(nullable = false, length = 36)
    private String familyId;

    @Version
    private long versione;

    protected AuthRefreshSession() {
    }

    public AuthRefreshSession(String id, Long utenteId, String tokenHash, Instant expiresAt, String familyId) {
        this.id = id;
        this.utenteId = utenteId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.familyId = familyId;
        this.revoked = false;
    }

    public String getId() {
        return id;
    }

    public Long getUtenteId() {
        return utenteId;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public String getFamilyId() {
        return familyId;
    }
}
