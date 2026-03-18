package com.email.smart_email_writer.controller;

import com.email.smart_email_writer.model.EmailRequest;
import com.email.smart_email_writer.service.EmailGeneratorService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")

public class EmailGeneratorController {


    @Autowired
    private EmailGeneratorService service;

    @PostMapping("/generate")
    public ResponseEntity<String> emailGenerator(@RequestBody EmailRequest emailRequest){
        String response=service.generateEmailReply(emailRequest);

        System.out.println(response);
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
