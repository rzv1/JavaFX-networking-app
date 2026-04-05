package persistence.repository;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;

public class EncryptUtils {
    private static SecretKeySpec secretKey;
    private static final String ALGORITHM = "AES";
    protected final String mySecretKey = "mpp";

    private static void prepareSecretKey(String myKey) {
        MessageDigest sha = null;
        try {
            byte[] key = myKey.getBytes(StandardCharsets.UTF_8);
            sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16);
            secretKey = new SecretKeySpec(key, ALGORITHM);
        } catch (NoSuchAlgorithmException e){
            System.err.println("Invalid encryption algorithm");
        }
    }

    public static String encrypt(String strToEncrypt, String secret) {
        try {
            prepareSecretKey(secret);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] strBytes = cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(strBytes);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException e) {
            System.err.println("Invalid encryption algorithm");
        } catch (InvalidKeyException e) {
            System.err.println("Invalid key");
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            System.err.println("Cypher encryption error");
        }
        return null;
    }

    public static void main(String[] args) {
        System.out.println(encrypt("john", "mpp"));
    }
}
