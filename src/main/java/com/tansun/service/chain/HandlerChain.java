package com.tansun.service.chain;

import com.tansun.common.Handler;
import com.tansun.common.Request;
import com.tansun.common.Response;

import java.util.ArrayList;
import java.util.List;

public class HandlerChain {
    private List<Handler> handlers = new ArrayList<>();

    public void addHandler(Handler handler) {
        handlers.add(handler);
    }

    public void execute(Request request, Response response) {
        for (Handler handler : handlers) {
            handler.handle(request, response);
        }
    }
}
