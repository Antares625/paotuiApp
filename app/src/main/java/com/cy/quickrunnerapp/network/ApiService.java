package com.cy.quickrunnerapp.network;

import com.cy.quickrunnerapp.model.AcceptOrderRequest;
import com.cy.quickrunnerapp.model.AcceptOrderResponse;
import com.cy.quickrunnerapp.model.CreateOrderRequest;
import com.cy.quickrunnerapp.model.LoginRequest;
import com.cy.quickrunnerapp.model.LoginResponse;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.model.OrderResponse;
import com.cy.quickrunnerapp.model.RegistrationRequest;
import com.cy.quickrunnerapp.model.RegistrationResponse;
import com.cy.quickrunnerapp.model.OrderListResponse;
import com.cy.quickrunnerapp.model.UpdateOrderRequest;
import com.cy.quickrunnerapp.model.UpdateOrderResponse;
import com.cy.quickrunnerapp.model.UserInfoResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("api/auth/register")
    Call<RegistrationResponse> register(@Body RegistrationRequest registrationRequest);

    @GET("api/orders/list")
    Call<OrderListResponse> getOrderList(@Query("customerId") Long customerId,
                                         @Query("courierId") Long courierId,
                                         @Query("page") int page,
                                         @Query("size") int size);

    @POST("api/orders/create")
    Call<OrderResponse> createOrder(@Body CreateOrderRequest request);

    // 接单接口
    @PUT("api/orders/accept")
    Call<AcceptOrderResponse> acceptOrder(@Body AcceptOrderRequest request);


    @PUT("api/orders/update")
    Call<UpdateOrderResponse> updateOrderStatus(@Body UpdateOrderRequest request);

    @GET("/api/users/me")
    Call<UserInfoResponse> getUserInfo();

    @GET("api/orders/{orderId}")
    Call<OrderDetailResponse> getOrderDetail(@Path("orderId") Long orderId);

    @POST("/api/location/update")
    Call<Void> updateCourierLocation(@Query("userId") Long userId, @Query("location") String location);

    @POST("/api/dispatch/working-status")
    Call<Void> updateWorkingStatus(@Query("userId") Long userId, @Query("isWorking") boolean isWorking);

    // ApiService 接口新增方法
    @GET("/api/location/couriers")
    Call<Map<String, Double>> getCourierLocation(@Query("courierId") Long courierId);

    @GET("/api/pay/orderInfo")
    Call<Map<String, String>> getAlipayOrderInfo(
            @Query("orderId") long orderId,
            @Query("amount") double amount
    );








    // 其它接口可继续定义，如 getOrderDetail, createOrder, acceptOrder 等
}
