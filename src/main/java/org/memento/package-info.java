/**
 * <p>Dieses Package ist für die Umsetzung des <strong>Memento Entwurfsmusters</strong>
 * zuständig, das für das Zurücknehmen von Spielzügen eingesetzt wird.</p>
 *
 * <p>Der {@link org.memento.Caretaker} bewahrt die Memento Objekte auf und steuert das Match
 * zur Wiederherstellung oder Erstellung von Mementos an.</p>
 *
 * <p>Weiterhin Teil des Entwurfsmusters ist der {@link org.controller.MatchController},
 * der den Caretaker referenziert und bei User-Input die Memento Funktionalitäten
 * auf dem Caretaker aufruft. Dazu gehört außerdem das {@link org.model.match.Match}
 * als {@link org.memento.MementoOriginator}, dessen frühere Zustände gespeichert werden.</p>
 */
package org.memento;