package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import team.five.evstationbasedrentalsystem.dto.response.RecaptchaVerifyResponse;

@Service
public class RecaptchaService {

    @Value("${recaptcha.secret-key}")
    private String secretKey;

    @Value("${recaptcha.enabled:true}")
    private boolean enabled;

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    public boolean verify(String token, String remoteIp) {
        if (!enabled) return true;

        try {
            RestTemplate restTemplate = new RestTemplate();

            String body = "secret=" + secretKey + "&response=" + token +
                    (remoteIp != null ? "&remoteip=" + remoteIp : "");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            ResponseEntity<RecaptchaVerifyResponse> response = restTemplate.exchange(
                    VERIFY_URL,
                    HttpMethod.POST,
                    request,
                    RecaptchaVerifyResponse.class
            );

            RecaptchaVerifyResponse result = response.getBody();
            return result != null && result.isSuccess();
        } catch (Exception e) {
            System.err.println("❌ reCAPTCHA verification failed: " + e.getMessage());
            return false;
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
