package com.tansun.service.chain;

import com.tansun.common.Handler;
import com.tansun.common.Request;
import com.tansun.common.Response;

public class ConcreteHandlerB implements Handler {
    @Override
    public void handle(Request request, Response response) {

        response.setData(response.getData() + "B");
    }
}