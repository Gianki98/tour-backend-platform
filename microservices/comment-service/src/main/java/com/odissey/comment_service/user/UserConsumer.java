package com.odissey.comment_service.user;

import com.odissey.comment_service.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserConsumer {

    private final UserRepository userRepository;

    @RabbitListener(queues = RabbitConfig.USER_QUEUE)
    public void counsumerUserUpdate(User user){
        log.info(">>> Ricevuto messaggio da auth-service: "+user.toString());
        // insert / update di user
        userRepository.upsert(user);
    }
}
