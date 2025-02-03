package org.model;

public enum MatchState
{
RUNNING,
STOPPED;

public boolean isRunning() {
    return this.equals(MatchState.RUNNING);
}


}
