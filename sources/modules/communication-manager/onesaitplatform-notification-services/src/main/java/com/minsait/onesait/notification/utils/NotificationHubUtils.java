package com.minsait.onesait.notification.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Base64.Encoder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class NotificationHubUtils {

	public static String GetSASToken(String resourceUri, String keyName, String key) {
		final long epoch = System.currentTimeMillis() / 1000L;
		final int week = 60 * 60 * 24 * 7;
		// final String expiry = Long.toString(epoch + week);
		final long expiry = 1768662506;
		String sasToken = null;
		try {
			final String stringToSign = URLEncoder.encode(resourceUri, "UTF-8") + "\n" + expiry;
			final String signature = getHMAC256(key, stringToSign);
			sasToken = "SharedAccessSignature sr=" + URLEncoder.encode(resourceUri, "UTF-8") + "&sig="
					+ URLEncoder.encode(signature, "UTF-8") + "&se=" + expiry + "&skn=" + keyName;
		} catch (final UnsupportedEncodingException e) {

			e.printStackTrace();
		}

		return sasToken;
	}

	public static String getHMAC256(String key, String input) {
		Mac sha256_HMAC = null;
		String hash = null;
		try {
			sha256_HMAC = Mac.getInstance("HmacSHA256");
			final SecretKeySpec secret_key = new SecretKeySpec(key.getBytes(), "HmacSHA256");
			sha256_HMAC.init(secret_key);
			final Encoder encoder = Base64.getEncoder();

			hash = new String(encoder.encode(sha256_HMAC.doFinal(input.getBytes("UTF-8"))));

		} catch (final InvalidKeyException e) {
			e.printStackTrace();
		} catch (final NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (final IllegalStateException e) {
			e.printStackTrace();
		} catch (final UnsupportedEncodingException e) {
			e.printStackTrace();
		}

		return hash;
	}

}
