package com.tansun.service.chain;

import com.tansun.common.Handler;
import com.tansun.common.Request;
import com.tansun.common.Response;

public class ConcreteHandlerA implements Handler {
    @Override
    public void handle(Request request, Response response) {
        response.setData(response.getData() + "A");
    }
}


