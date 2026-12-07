package com.demo.payment.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TokenizationService {

    public String tokenize(String cardNo) {

        return "TK_"
                + UUID.randomUUID()
                .toString()
                .replace("-","")
                .substring(0,16);
    }
}