package org.util;

public class UnderConstruction extends RuntimeException
{
    public UnderConstruction()
    {
        this("");
    }

    public UnderConstruction(String message)
    {
        super(message);
    }
}
