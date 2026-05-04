package de.pm.awk.usecase.impl;

import de.pm.awk.model.Benutzer;

import de.pm.awk.usecase.ILoginverwaltung;
public class Loginverwaltung extends GenericDAO<Benutzer> implements ILoginverwaltung {

    public Loginverwaltung() {
        super(Benutzer.class);
    }

    public void registrieren(String username, String passwort) {

        if (isInvalidInput(username, passwort)) {
            throw new IllegalArgumentException("Username oder Passwort darf nicht leer sein");
        }

        if (!username.matches("[a-zA-Z0-9]+")) {
            throw new IllegalArgumentException("Username ungültig (Keine Sonderzeichen)");
        }

        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("Benutzer existiert bereits");
        }

        Benutzer benutzer = new Benutzer();
        benutzer.setUsername(username);
        benutzer.setPasswort(passwort);
        super.save(benutzer);
    }

    public Benutzer login(String username, String passwort) {

        if (isInvalidInput(username, passwort)) {
            return null;
        }

        Benutzer benutzer = findByUsername(username);

        if (isInvalidUser(benutzer)) {
            return null;
        }

        if (isSuccessfulLogin(benutzer, passwort)) {
            resetLoginState(benutzer);
            return benutzer;
        }

        handleFailedLogin(benutzer);
        return null;
    }

    // ---------------- Hilfsmethoden (reduzieren Complexity) ----------------

    private boolean isInvalidInput(String username, String passwort) {
        return username == null || username.isBlank()
                || passwort == null || passwort.isBlank();
    }

    private boolean isInvalidUser(Benutzer benutzer) {
        return benutzer == null || benutzer.isGesperrt();
    }

    private boolean isSuccessfulLogin(Benutzer benutzer, String passwort) {
        return benutzer.getPasswort().equals(passwort);
    }

    private void handleFailedLogin(Benutzer benutzer) {
        benutzer.setFehlversuche(benutzer.getFehlversuche() + 1);

        if (benutzer.getFehlversuche() >= 3) {
            benutzer.setGesperrt(true);
        }

        update(benutzer);
    }

    private void resetLoginState(Benutzer benutzer) {
        benutzer.setFehlversuche(0);
        update(benutzer);
    }

    public Benutzer findByUsername(String username) {
        try {
            return em.createQuery(
                    "SELECT b FROM Benutzer b WHERE b.username = :username",
                    Benutzer.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}