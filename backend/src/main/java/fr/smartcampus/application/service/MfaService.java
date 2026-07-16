package fr.smartcampus.application.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import fr.smartcampus.domain.entity.MfaSettings;
import fr.smartcampus.infrastructure.persistence.repository.MfaSettingsRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MfaService {

    private final MfaSettingsRepository mfaSettingsRepository;

    private static final String TOTP_ALGORITHM = "HmacSHA1";
    private static final int TOTP_DIGITS = 6;
    private static final int TOTP_PERIOD = 30;
    private static final int BACKUP_CODES_COUNT = 10;

    public MfaSettings enableMfa(Long userId) {
        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElseGet(() -> MfaSettings.builder()
                        .userId(userId)
                        .build());

        String secret = generateSecret();
        settings.setTotpSecret(secret);
        settings.setMfaEnabled(false); // Not enabled until verified
        settings.setTotpVerified(false);

        return mfaSettingsRepository.save(settings);
    }

    public String getQrCodeUri(Long userId, String issuerName) {
        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("MFA not initialized"));

        String secret = settings.getTotpSecret();
        return String.format("otpauth://totp/%s:user-%d?secret=%s&issuer=%s&digits=%d&period=%d",
                issuerName, userId, secret, issuerName, TOTP_DIGITS, TOTP_PERIOD);
    }

    public byte[] getQrCodeImage(String uri) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(uri, BarcodeFormat.QR_CODE, 250, 250);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    public boolean verifyTotp(Long userId, String code) {
        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("MFA not initialized"));

        if (settings.getTotpSecret() == null) {
            throw new BadRequestException("MFA not properly configured");
        }

        // Check current and previous time window (allow 30s drift)
        long currentTime = Instant.now().getEpochSecond();
        for (int i = -1; i <= 1; i++) {
            long timeStep = (currentTime / TOTP_PERIOD) + i;
            String expectedCode = generateTotpCode(settings.getTotpSecret(), timeStep);
            if (expectedCode.equals(code)) {
                return true;
            }
        }
        return false;
    }

    public void verifyAndEnable(Long userId, String code) {
        if (!verifyTotp(userId, code)) {
            throw new BadRequestException("Invalid verification code");
        }

        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("MFA not initialized"));

        settings.setMfaEnabled(true);
        settings.setTotpVerified(true);
        settings.setBackupCodes(generateBackupCodes());

        mfaSettingsRepository.save(settings);
        log.info("MFA enabled for user {}", userId);
    }

    public void disableMfa(Long userId, String code) {
        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("MFA not configured"));

        if (!settings.isMfaEnabled()) {
            throw new BadRequestException("MFA is not enabled");
        }

        // Verify current code before disabling
        if (!verifyTotp(userId, code)) {
            throw new BadRequestException("Invalid verification code");
        }

        settings.setMfaEnabled(false);
        settings.setTotpVerified(false);
        settings.setTotpSecret(null);
        settings.setBackupCodes(null);

        mfaSettingsRepository.save(settings);
        log.info("MFA disabled for user {}", userId);
    }

    @Transactional(readOnly = true)
    public Optional<MfaSettings> getMfaSettings(Long userId) {
        return mfaSettingsRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public boolean isMfaEnabled(Long userId) {
        return mfaSettingsRepository.existsByUserIdAndMfaEnabledTrue(userId);
    }

    private String generateSecret() {
        byte[] buffer = new byte[20];
        new SecureRandom().nextBytes(buffer);
        return Base64.getEncoder().encodeToString(buffer);
    }

    private String generateTotpCode(String secret, long timeStep) {
        try {
            byte[] key = Base64.getDecoder().decode(secret);
            byte[] timeBytes = new byte[8];
            long time = timeStep;
            for (int i = 7; i >= 0; i--) {
                timeBytes[i] = (byte) (time & 0xff);
                time >>= 8;
            }

            Mac mac = Mac.getInstance(TOTP_ALGORITHM);
            mac.init(new SecretKeySpec(key, TOTP_ALGORITHM));
            byte[] hash = mac.doFinal(timeBytes);

            int offset = hash[hash.length - 1] & 0xf;
            int code = ((hash[offset] & 0x7f) << 24) |
                       ((hash[offset + 1] & 0xff) << 16) |
                       ((hash[offset + 2] & 0xff) << 8) |
                       (hash[offset + 3] & 0xff);

            code = code % (int) Math.pow(10, TOTP_DIGITS);
            return String.format("%0" + TOTP_DIGITS + "d", code);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate TOTP code", e);
        }
    }

    private String generateBackupCodes() {
        SecureRandom random = new SecureRandom();
        StringBuilder codes = new StringBuilder();
        for (int i = 0; i < BACKUP_CODES_COUNT; i++) {
            int code = random.nextInt(900000) + 100000;
            codes.append(code);
            if (i < BACKUP_CODES_COUNT - 1) {
                codes.append(",");
            }
        }
        return codes.toString();
    }
}
