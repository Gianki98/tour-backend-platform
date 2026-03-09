package com.odissey.auth_service.dto.request;

import com.odissey.auth_service.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class UserRabbitMessage {

    private int id;
    private String name; // corrisponde allo username

    public static UserRabbitMessage fromEntityToRabbitMessage(User user){
        return new UserRabbitMessage(user.getId(), user.getUsername());
    }
}
