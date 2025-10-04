
package com.olx.resale.app.service.impl;

import com.olx.resale.app.entity.Message;
import com.olx.resale.app.entity.Product;
import com.olx.resale.app.entity.User;
import com.olx.resale.app.entity.enums.Role;
import com.olx.resale.app.payload.ManageProductResponse;
import com.olx.resale.app.payload.MessageRequest;
import com.olx.resale.app.payload.MessageResponse;
import com.olx.resale.app.repository.MessageRepository;
import com.olx.resale.app.repository.ProductRepository;
import com.olx.resale.app.repository.UserRepository;
import com.olx.resale.app.service.MessageService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthServiceImpl authService;

    @Transactional
    public MessageResponse sendMessage(MessageRequest messageRequest) {
        log.info("Received request to send a message: {}", messageRequest);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User sender = (User) authentication.getPrincipal();
        log.info("Authenticated sender: {}", sender.getName());

        Product product = productRepository.findById(messageRequest.getProduct())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        log.info("Product found: {}", product.getProductName());


        Long sellerId = product.getCustomerId();
        User sellerDetails = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        log.info("Seller details fetched: {}", sellerDetails.getName());

        if (sender.getId().equals(sellerId)) {
            log.error("Sender and seller are the same. Cannot send a message to self.");
            throw new IllegalArgumentException("Seller cannot send a message to themselves");
        }

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(sellerDetails);
        message.setProduct(product);
        message.setMessage(messageRequest.getMessage());
        message.setTimestamp(LocalDateTime.now());
        log.info("Message created: {}", message);

        Message savedMessage = messageRepository.save(message);
        log.info("Message saved successfully with ID: {}", savedMessage.getId());

        return new MessageResponse(
                product.getId(),
                sender.getName(),
                sellerDetails.getName(),
                product.getProductName(),
                savedMessage.getMessage(),
                savedMessage.getTimestamp()
        );
    }

    public List<ManageProductResponse> getMessagesByProductId(long productId) {
        log.info("Fetching messages for product ID: {}", productId);

        List<Message> messages = messageRepository.findByProductId(productId);
        log.info("Found {} messages for product ID: {}", messages.size(), productId);

        return messages.stream().map(message -> {
            String sender = message.getSender().getName();
            String receiver = message.getReceiver().getName();
            log.info("Processing message between sender: {} and receiver: {}", sender, receiver);

            return new ManageProductResponse(
                    message.getProduct().getId(),
                    sender,
                    receiver,
                    message.getMessage(),
                    message.getTimestamp()
            );
        }).collect(Collectors.toList());
    }

}
