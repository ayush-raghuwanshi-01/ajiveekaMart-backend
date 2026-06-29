package com.mapit.sup.srlmOnWheels.serviceImpl;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapit.sup.srlmOnWheels.service.SamagraService;
import com.mapit.sup.trade.config.SamagraConfig;

@Service
public class SamagraServiceImpl implements SamagraService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private SamagraConfig config;

    @Override
    public Object fetchSamagraData(String samagraId) {

        try {

            // Timestamp
            String timeStamp =
                    new SimpleDateFormat("ddMMyyyyHHmmss")
                            .format(new Date());

            // Generate Token
            String token =
                    calculateMD5Hash(
                            timeStamp + config.getTokenKey()
                    );

            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Request Body
            Map<String, Object> requestBody = new HashMap<>();

            requestBody.put("MemberId", samagraId);
            requestBody.put("serviceCode",
                    config.getServiceCode());

            requestBody.put("deptCode",
                    config.getDeptCode());

            requestBody.put("TimeStamp",
                    timeStamp);

            requestBody.put("applicationCode",
                    config.getAppCode());

            requestBody.put("Token", token);

            HttpEntity<Map<String, Object>> requestEntity =
                    new HttpEntity<>(requestBody, headers);

            // API Call
            String response =
                    restTemplate.postForObject(
                            config.getApiUrl(),
                            requestEntity,
                            String.class
                    );
            
            System.out.println("RAW RESPONSE : " + response);

            response = response
                    .replace("\uFEFF", "")
                    .trim();

            System.out.println("AFTER BOM REMOVE : " + response);

            // Remove BOM if exists
            response = removeBom(response);

            ObjectMapper mapper = new ObjectMapper();

            JsonNode jsonNode =
                    mapper.readTree(response);

            String status =
                    jsonNode.path("Status").asText();

            String requestIP =
                    jsonNode.path("RequestIP").asText();

            String msg =
                    jsonNode.path("Msg").asText();

            Map<String, Object> resultMap =
                    new HashMap<>();

            resultMap.put("requestIP", requestIP);

            // Success
            if ("1".equals(status)) {

                String decryptedData =
                        getDecryptData(msg);

                resultMap.put(
                        "samagraData",
                        decryptedData
                );

            } else {

                resultMap.put(
                        "samagraData",
                        msg
                );
            }

            return resultMap;

        } catch (Exception e) {

            e.printStackTrace();

            Map<String, Object> errorMap =
                    new HashMap<>();

            errorMap.put(
                    "error",
                    e.getMessage()
            );

            return errorMap;
        }
    }

    // =========================
    // MD5 HASH
    // =========================

    public String calculateMD5Hash(String input) {

        try {

            MessageDigest md =
                    MessageDigest.getInstance("MD5");

            byte[] messageDigest =
                    md.digest(input.getBytes());

            BigInteger no =
                    new BigInteger(1, messageDigest);

            String hashText =
                    no.toString(16);

            while (hashText.length() < 32) {

                hashText = "0" + hashText;
            }

            return hashText.toUpperCase();

        } catch (NoSuchAlgorithmException e) {

            throw new RuntimeException(e);
        }
    }

    // =========================
    // DECRYPT
    // =========================

    public String getDecryptData(
            String stringToDecrypt) {

        try {

            stringToDecrypt =
                    stringToDecrypt.replace(" ", "+");

            byte[] combined =
                    Base64.getDecoder()
                            .decode(stringToDecrypt);

            // IV
            byte[] ivBytes =
                    Arrays.copyOfRange(
                            combined,
                            0,
                            12
                    );

            // Encrypted bytes
            byte[] encryptedBytes =
                    Arrays.copyOfRange(
                            combined,
                            12,
                            combined.length
                    );

            // AES Key
            byte[] keyBytes =
                    Arrays.copyOf(
                            config.getEncryptKey()
                                    .getBytes(
                                            StandardCharsets.UTF_8
                                    ),
                            16
                    );

            SecretKeySpec secretKey =
                    new SecretKeySpec(
                            keyBytes,
                            "AES"
                    );

            GCMParameterSpec gcmSpec =
                    new GCMParameterSpec(
                            128,
                            ivBytes
                    );

            Cipher cipher =
                    Cipher.getInstance(
                            "AES/GCM/NoPadding"
                    );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    gcmSpec
            );

            byte[] decryptedBytes =
                    cipher.doFinal(encryptedBytes);

            return new String(
                    decryptedBytes,
                    StandardCharsets.UTF_8
            );

        } catch (Exception ex) {

            ex.printStackTrace();
        }

        return null;
    }

    // =========================
    // REMOVE BOM
    // =========================

    public String removeBom(String data) {

        if (data != null &&
                data.startsWith("\uFEFF")) {

            data = data.substring(1);
        }

        return data;
    }
}
