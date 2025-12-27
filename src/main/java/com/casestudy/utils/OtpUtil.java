package com.casestudy.utils;

import java.util.Random;

public class OtpUtil {

    public static String generateOtpCode() throws Exception{
        int otpLength = 6;

        Random random = new Random();
        StringBuilder otpCode = new StringBuilder(otpLength);

        for(int i = 0; i < otpLength; i++){
            otpCode.append(random.nextInt(10));
        }

        return otpCode.toString();
    }
}
