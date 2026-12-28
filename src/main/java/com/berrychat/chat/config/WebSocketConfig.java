package com.berrychat.chat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtDecoder decoder;
    public WebSocketConfig(JwtDecoder decoder) { this.decoder = decoder; }

    @Override public void registerStompEndpoints(StompEndpointRegistry registry) { registry.addEndpoint("/ws"); }

    @Override public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue");
        registry.setApplicationDestinationPrefixes("/app");
    }

    // Checks the JWT on connect and limits each user to their own queue.
    @Override public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor a = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (a == null || a.getCommand() == null) return message;
                StompCommand cmd = a.getCommand();
                if (cmd == StompCommand.CONNECT || cmd == StompCommand.STOMP) {
                    String header = a.getFirstNativeHeader("Authorization");
                    if (header == null || !header.startsWith("Bearer ")) throw new MessagingException("Login required");
                    a.setUser(new JwtAuthenticationToken(decoder.decode(header.substring(7))));
                } else if (cmd != StompCommand.DISCONNECT) {
                    String d = a.getDestination();
                    if (a.getUser() == null
                            || (cmd == StompCommand.SUBSCRIBE && (d == null || !d.startsWith("/user/queue/")))
                            || (cmd == StompCommand.SEND && (d == null || !d.startsWith("/app/"))))
                        throw new MessagingException("Not allowed");
                }
                return message;
            }
        });
    }
}
