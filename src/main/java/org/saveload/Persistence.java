package org.saveload;

import org.controller.MatchController;
import org.model.match.Match;

// TODO: After unifying persistence classes, edit javadoc
/**
 * <p>Dieses Interface wird zur Implementierung von persistenten Speicherungstechniken für die
 * {@link Match} Speicherung verwendet.</p>
 *
 * <p>Dieses Interface ist Teil des <strong>Dependency Injection Entwurfsmusters</strong>:
 * Methodenaufrufe des Clients zum Laden und Speichern geschehen durch Injektion eines beliebigen
 * Objekts, das dieses Interface implementiert. Somit ist das Speichern und Laden nicht an die
 * eigentliche Implementierung dieser Funktionen gekoppelt und kann durch beliebige Konfigurationen
 * umgesetzt werden.</p>
 *
 * <p>Zur Veranschaulichung sind hier diese Klassen implementiert: <br>
 * {@link SaveSlot} - Speichern und Laden aus voreingestellten Speicherslots <br>
 * {@link CustomSaveFile} - Speichern und Laden aus einer benutzerdefinierten Datei <br>
 * {@link DeveloperSave} - Speichern und Laden für Testzwecke <br>
 * {@link DummyPersistence} - Ein Fake, der Speichern und Laden nur vortäuscht. Geeignet für Tests,
 * (insbesondere an {@link MatchController}), die nichts mit Speichern und Laden zu tun haben und
 * davon unabhängig bleiben sollen. Auch das ist ein sehr häufiger Einsatzbereich für Dependency
 * Injection</p>
 */
public interface Persistence
{
	boolean save(Match match);

	Match load();

	boolean delete();

	boolean exists();
}
