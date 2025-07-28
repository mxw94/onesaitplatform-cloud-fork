package com.minsait.onesait.platform.keycloak.util;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import org.jboss.logging.Logger;

public class PasswordEncoder {

	private static final Logger LOGGER = Logger.getLogger(PasswordEncoder.class);
	protected static final int ITERATIONS = 5;
	protected static final String SALT_KEY = "PveFT7isDjGYFTaYhc2Fzw==";

	public static synchronized String encodeSHA256(String password, String saltKey) {
		String encodedPassword = null;
		final byte[] salt = base64ToByte(saltKey);

		MessageDigest digest = null;
		try {
			digest = MessageDigest.getInstance("SHA-256");
			digest.reset();
			digest.update(salt);
		} catch (final NoSuchAlgorithmException e) {
			LOGGER.error("encodeSHA256", e);
			throw new RuntimeException(e);
		}

		byte[] btPass = null;
		try {
			btPass = digest.digest(password.getBytes("UTF-8"));
			for (int i = 0; i < ITERATIONS; i++) {
				digest.reset();
				btPass = digest.digest(btPass);
			}

			encodedPassword = byteToBase64(btPass);
			return encodedPassword;
		} catch (final UnsupportedEncodingException e) {
			LOGGER.error("encodeSHA256", e);
			throw new RuntimeException(e);
		}

	}

	public static synchronized String encodeSHA256(String password) {
		return encodeSHA256(password, SALT_KEY);
	}

	protected static byte[] base64ToByte(String str) {
		return Base64.getDecoder().decode(str);
	}

	protected static String byteToBase64(byte[] bt) {
		return Base64.getEncoder().encodeToString(bt);
	}

}
