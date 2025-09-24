package com.cy.quickrunnerapp.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okhttp3.OkHttpClient;

public class WebSocketManager {

    public interface OrderUpdateListener {
        void onOrderUpdate(String message);
    }

    private static final int NORMAL_CLOSURE_STATUS = 1000;
    private WebSocket webSocket;
    private OrderUpdateListener listener;
    private OkHttpClient client;
    private Context context;

    public WebSocketManager(Context context, OrderUpdateListener listener) {
        this.context = context;
        this.listener = listener;
        client = new OkHttpClient();
    }

    public void connect(long courierId) {
        // 替换为你后端实际的 WebSocket 地址
        String wsUrl = "ws://localhost:8080/ws/orders?userId=" + courierId;
        Request request = new Request.Builder()
                .url(wsUrl)
                .build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                Log.d("WebSocket", "连接成功");
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d("WebSocket", "收到消息：" + text);
                if (listener != null) {
                    listener.onOrderUpdate(text);
                }
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(NORMAL_CLOSURE_STATUS, null);
                Log.d("WebSocket", "正在关闭: " + code + " " + reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, @Nullable Response response) {
                Log.e("WebSocket", "连接失败：" + t.getMessage());
            }
        });
    }

    public void disconnect() {
        if (webSocket != null) {
            webSocket.close(NORMAL_CLOSURE_STATUS, "关闭连接");
        }
    }
}
