package com.odissey.comment_service.exception;

import lombok.Getter;

@Getter
public class Exception500Update extends RuntimeException{

    private final String errMsg;

    public Exception500Update(String errMsg){
        super(String.format(errMsg));
        this.errMsg = errMsg;
    }
}
