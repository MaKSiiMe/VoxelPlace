package fr.voxelplace.minecraft;

import java.util.BitSet;

/**
 * Protège les pixels reçus en direct pendant un rechargement de la fenêtre.
 *
 * Un rechargement (/api/grid/window) prend un instantané de la toile puis le
 * dessine sur plusieurs ticks. Un pixel posé entre-temps (en jeu ou sur le
 * site) est plus récent que l'instantané : sans garde, le redessin le
 * repeindrait avec l'ancienne couleur. Le suivi commence avant l'envoi de la
 * requête, si bien que tout pixel reçu après la prise possible de l'instantané
 * est conservé.
 *
 * Les méthodes sont synchronisées sur l'instance : l'appelant peut prendre le
 * même verrou pour rendre « vérifier puis écrire » atomique.
 */
final class RefreshGuard {

    private final BitSet touched = new BitSet();
    private int active = 0;

    /** Un rechargement commence (avant la requête HTTP). */
    synchronized void begin() {
        if (active++ == 0) touched.clear();
    }

    /** Un rechargement est fini (dessiné ou abandonné). */
    synchronized void end() {
        if (active > 0) active--;
        if (active == 0) touched.clear();
    }

    /** Un pixel vient d'être mis à jour en direct. */
    synchronized void touch(int index) {
        if (active > 0) touched.set(index);
    }

    /** Vrai si le redessin en cours doit laisser ce pixel tel quel. */
    synchronized boolean isTouched(int index) {
        return touched.get(index);
    }

    synchronized boolean isActive() {
        return active > 0;
    }
}
