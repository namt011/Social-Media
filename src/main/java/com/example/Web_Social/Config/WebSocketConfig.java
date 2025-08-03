package com.example.Web_Social.Config;

import com.example.Web_Social.Component.AuthChannelInterceptorAdapter;
import com.example.Web_Social.Security.WebSocketAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private WebSocketAuthInterceptor webSocketAuthInterceptor;

    private final AuthChannelInterceptorAdapter authInterceptor;

    // Inject interceptor qua constructor
    public WebSocketConfig(AuthChannelInterceptorAdapter authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(authInterceptor); // Đăng ký interceptor
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Đường dẫn prefix cho các destination khi server gửi message về client
        registry.enableSimpleBroker("/topic", "/queue");

        // Prefix khi client gửi message lên server
        registry.setApplicationDestinationPrefixes("/app");

        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint cho client kết nối WebSocket
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS(); // Hỗ trợ fallback nếu WebSocket không được hỗ trợ
    }

}