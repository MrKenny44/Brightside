package org.online;

public record CommandToEndTurn(String assumptionHash) implements CommandForHost
{}
