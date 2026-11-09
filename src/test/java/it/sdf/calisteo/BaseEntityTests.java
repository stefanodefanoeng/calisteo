package it.sdf.calisteo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.sdf.calisteo.entity.Utente;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class BaseEntityTests {

    @Test
    void newEntityHasNoArchiveMetadata() {
        Utente entity = new Utente();
        assertFalse(entity.isArchived());
        assertNull(entity.getArchivedAt());
        assertNull(entity.getArchivedBy());
        assertNull(entity.getArchiveReason());
    }

    @Test
    void archiveFieldsCanBeSetIndependently() {
        Utente entity = new Utente();
        LocalDateTime archivedAt = LocalDateTime.of(2026, 10, 31, 22, 15);
        entity.setArchived(true);
        entity.setArchivedAt(archivedAt);
        entity.setArchivedBy(42L);
        entity.setArchiveReason("Account non utilizzato");

        assertTrue(entity.isArchived());
        assertEquals(archivedAt, entity.getArchivedAt());
        assertEquals(42L, entity.getArchivedBy());
        assertEquals("Account non utilizzato", entity.getArchiveReason());
        assertNull(entity.getUpdatedAt());
        assertNull(entity.getUpdatedBy());
    }
}
