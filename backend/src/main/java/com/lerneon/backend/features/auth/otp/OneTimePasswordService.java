package com.lerneon.backend.features.auth.otp;

import com.lerneon.backend.models.enums.VerificationType;
import com.lerneon.backend.models.payload.request.VerifyOTPRequest;

public interface OneTimePasswordService {

    void sendOneTimePasswordMail(String email, VerificationType verificationType);

    OneTimePassword verifyOneTimePassword(VerifyOTPRequest verifyOTPRequest);
}
