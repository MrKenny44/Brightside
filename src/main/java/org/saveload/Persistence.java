package org.saveload;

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
 * <p>Zur Veranschaulichung sind hier zwei konkrete Klassen implementiert: <br>
 * {@link SlotSave} - Speichern und Laden aus voreingestellten Speicherslots <br>
 * {@link FileSave} - Speichern und Laden aus einer externen Datei</p>
 */
public interface Persistence
{
	/**
	 * Dateikennung der json Datei der automatischen Speicherung.
	 */
	String SAVE_SLOT_AUTO = "autosave.json";

	boolean save(Match match);

	Match load();

	boolean delete();

	boolean exists();
}
