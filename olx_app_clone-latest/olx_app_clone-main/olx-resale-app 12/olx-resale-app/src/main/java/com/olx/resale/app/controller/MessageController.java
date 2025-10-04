package com.olx.resale.app.controller;

import com.olx.resale.app.payload.ManageProductResponse;
import com.olx.resale.app.payload.MessageRequest;
import com.olx.resale.app.payload.MessageResponse;
import com.olx.resale.app.service.MessageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name="4. Message Controller")
@RestController
@RequestMapping("/api/message")
public class MessageController {

    private static final Logger log = LoggerFactory.getLogger(MessageController.class);
    @Autowired
    private MessageService messageService;

    @Operation(summary = "POST operation to send the message by customer to the seller for cost negotiation.  ",
            description = "It is used to send the message by any customer for price negotiation .")
    @PreAuthorize("hasRole('SELLER') or hasRole('BUYER')")
    @PostMapping("/sendMessage")
    public ResponseEntity<MessageResponse> sendMessage(@RequestBody MessageRequest messageRequest) {
        log.info("Request received to send a message: {}", messageRequest);
        MessageResponse response = messageService.sendMessage(messageRequest);
        log.info("Message successfully sent: {}", response);
        return  ResponseEntity.ok(response);
    }

    @Operation(summary = "GET operation for getting all the message by product id. ",
            description = "It is used for getting all the message by product wise.")
    @GetMapping("/productId/{productId}")
    public ResponseEntity<List<ManageProductResponse>> getListOfMessagesByProductId(@PathVariable("productId") long productId) {
        log.info("request received to fetch messages for product ID: {}", productId);
        List<ManageProductResponse> messagesByProductId = messageService.getMessagesByProductId(productId);
        log.info("Fetched {} messages for product ID: {}", messagesByProductId.size(), productId);
        return ResponseEntity.ok(messagesByProductId);
    }

}