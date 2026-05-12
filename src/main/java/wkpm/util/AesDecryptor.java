package wkpm.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

public class AesDecryptor {

    private final String key;

    public AesDecryptor(String key) {
        this.key = key;
    }

    public String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isBlank()) return cipherText;
        try {
            byte[] encryptedBytes = Base64.getDecoder().decode(cipherText);
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(key.getBytes());
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            return new String(cipher.doFinal(encryptedBytes));
        } catch (Exception e) {
            throw new AesDecryptionException("Decryption failed — check secrets.properties aes.decrypt.key", e);
        }
    }

    public static class AesDecryptionException extends RuntimeException {
        public AesDecryptionException(String msg, Throwable cause) { super(msg, cause); }
    }
}
