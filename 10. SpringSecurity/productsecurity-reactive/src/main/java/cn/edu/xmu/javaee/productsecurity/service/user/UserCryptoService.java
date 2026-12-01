package cn.edu.xmu.javaee.productsecurity.service.user;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.config.security.UserDataProperties;
import cn.edu.xmu.javaee.productsecurity.repository.entity.AppUserEntity;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 用户敏感字段的 AES-GCM 加密和 HMAC-SHA256 防篡改校验。
 */
@Service
public class UserCryptoService {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static final byte FORMAT_VERSION = 1;
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final SecureRandom secureRandom = new SecureRandom();
    private final SecretKeySpec aesKey;
    private final SecretKeySpec hmacKey;

    public UserCryptoService(UserDataProperties properties) {
        byte[] aesBytes = Base64.getDecoder().decode(properties.aesKeyBase64());
        if (aesBytes.length != 32) {
            throw new IllegalStateException("USER_DATA_AES_KEY must be a Base64 encoded 32-byte key");
        }
        byte[] hmacBytes = Base64.getDecoder().decode(properties.hmacKeyBase64());
        if (hmacBytes.length < 32) {
            throw new IllegalStateException("USER_DATA_HMAC_KEY must contain at least 32 bytes");
        }
        this.aesKey = new SecretKeySpec(aesBytes, "AES");
        this.hmacKey = new SecretKeySpec(hmacBytes, HMAC_ALGORITHM);
    }

    /**
     * 将明文用户转换为加密实体并生成整行 HMAC。
     */
    public AppUserEntity protect(String username, String passwordHash, String name, String phone) {
        String nameEncrypted = encrypt(name);
        String phoneEncrypted = encrypt(phone);
        return new AppUserEntity(
                username,
                passwordHash,
                nameEncrypted,
                phoneEncrypted,
                sign(username, passwordHash, nameEncrypted, phoneEncrypted));
    }

    /**
     * 校验整行摘要后解密姓名和电话。
     */
    public DecryptedUserResult decryptAndVerify(AppUserEntity user) {
        String expected = sign(user.username(), user.passwordHash(),
                user.nameEncrypted(), user.phoneEncrypted());
        if (!MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                user.recordHmac().getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(ReturnNo.AUTH_USER_FORBIDDEN,
                    "User record integrity check failed");
        }
        return new DecryptedUserResult(
                user.username(),
                user.passwordHash(),
                decrypt(user.nameEncrypted()),
                decrypt(user.phoneEncrypted()));
    }

    private String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.allocate(1 + iv.length + ciphertext.length);
            buffer.put(FORMAT_VERSION);
            buffer.put(iv);
            buffer.put(ciphertext);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to encrypt user data", exception);
        }
    }

    private String decrypt(String encoded) {
        try {
            byte[] payload = Base64.getDecoder().decode(encoded);
            ByteBuffer buffer = ByteBuffer.wrap(payload);
            if (buffer.get() != FORMAT_VERSION) {
                throw new IllegalStateException("Unsupported encrypted user data format");
            }
            byte[] iv = new byte[GCM_IV_LENGTH];
            buffer.get(iv);
            byte[] ciphertext = new byte[buffer.remaining()];
            buffer.get(ciphertext);
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new BusinessException(ReturnNo.AUTH_USER_FORBIDDEN,
                    "User record decryption failed");
        }
    }

    private String sign(String username, String passwordHash, String nameEncrypted,
                        String phoneEncrypted) {
        String canonical = field(username) + field(passwordHash)
                + field(nameEncrypted) + field(phoneEncrypted);
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(hmacKey);
            return HexFormat.of().formatHex(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign user record", exception);
        }
    }

    private String field(String value) {
        return value.length() + ":" + value;
    }
}
