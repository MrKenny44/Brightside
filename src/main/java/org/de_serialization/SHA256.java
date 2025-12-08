package org.de_serialization;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class SHA256
{
	public String encodeText(String text)
	{
		try
		{
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] byteOfTextToHash = text.getBytes(StandardCharsets.UTF_8);
			byte[] hashedByteArray = digest.digest(byteOfTextToHash);
			return Base64.getEncoder().encodeToString(hashedByteArray);
		}
		catch (NoSuchAlgorithmException e)
		{
			throw new RuntimeException(e);
		}
	}

	public boolean verifyHash(String originalText, String originalHash)
	{
		if(originalHash == null || originalHash.isEmpty())
		{
			return false;
		}
		String newHash = encodeText(originalText);
		return originalHash.equals(newHash);
	}

}
