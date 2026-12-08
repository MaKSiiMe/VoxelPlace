package fr.voxelplace.minecraft;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefreshGuardTest {

    @Test
    void un_pixel_recu_pendant_le_rechargement_est_protege() {
        RefreshGuard guard = new RefreshGuard();
        guard.begin();
        guard.touch(42);
        assertTrue(guard.isTouched(42));
        assertFalse(guard.isTouched(43));
    }

    @Test
    void hors_rechargement_rien_n_est_protege() {
        RefreshGuard guard = new RefreshGuard();
        guard.touch(42);
        assertFalse(guard.isTouched(42));
        assertFalse(guard.isActive());
    }

    @Test
    void la_protection_cesse_a_la_fin_du_rechargement() {
        RefreshGuard guard = new RefreshGuard();
        guard.begin();
        guard.touch(7);
        guard.end();
        assertFalse(guard.isTouched(7));
        guard.begin();
        assertFalse(guard.isTouched(7), "un nouveau rechargement repart de zéro");
    }

    @Test
    void deux_rechargements_qui_se_chevauchent_gardent_la_protection_jusqu_au_dernier() {
        RefreshGuard guard = new RefreshGuard();
        guard.begin();             // grid:init
        guard.touch(1);
        guard.begin();             // canvas:reload pendant le premier redessin
        guard.touch(2);
        guard.end();               // le premier finit
        assertTrue(guard.isTouched(1));
        assertTrue(guard.isTouched(2));
        guard.end();               // le second finit
        assertFalse(guard.isTouched(1));
        assertFalse(guard.isActive());
    }

    @Test
    void une_fin_en_trop_ne_casse_pas_le_compteur() {
        RefreshGuard guard = new RefreshGuard();
        guard.end();
        guard.begin();
        guard.touch(3);
        assertTrue(guard.isTouched(3));
    }
}
