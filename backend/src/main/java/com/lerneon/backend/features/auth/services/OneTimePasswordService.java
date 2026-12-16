package com.lerneon.backend.features.auth.services;

import com.lerneon.backend.features.auth.models.entities.OneTimePassword;
import com.lerneon.backend.features.auth.models.payload.request.VerifyOTPRequest;
import com.lerneon.backend.models.enums.VerificationType;

public interface OneTimePasswordService {

    void sendOneTimePasswordMail(String email, VerificationType verificationType);

    OneTimePassword verifyOneTimePassword(VerifyOTPRequest verifyOTPRequest);
}
