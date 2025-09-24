package com.cy.quickrunnerapp.login;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.courier.CourierActivity;
import com.cy.quickrunnerapp.model.LoginRequest;
import com.cy.quickrunnerapp.model.LoginResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import com.cy.quickrunnerapp.user.UserActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private RadioGroup rgRole;
    private RadioButton rbUser, rbCourier;
    private Button btnLogin, btnRegister;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        rbUser = findViewById(R.id.rbUser);
        rbCourier = findViewById(R.id.rbCourier);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // 使用 ApiClient.getRetrofit(Context) 获取 Retrofit 实例
        apiService = ApiClient.getRetrofit(this).create(ApiService.class);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                login();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // 跳转到注册界面
                Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
                startActivity(intent);
            }
        });
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 根据 RadioGroup 选择角色，默认 "user"
        String role = "user";
        int selectedId = rgRole.getCheckedRadioButtonId();
        if (selectedId == rbCourier.getId()) {
            role = "courier";
        }

        if (username.isEmpty() || password.isEmpty()){
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        request.setRole(role);

        Call<LoginResponse> call = apiService.login(request);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if ("Login successful".equals(loginResponse.getMessage())) {
                        Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();

                        // 保存 token 到 SharedPreferences
                        SharedPreferences sp = getSharedPreferences("user_info", Context.MODE_PRIVATE);
                        sp.edit()
                                .putString("token", loginResponse.getToken())
                                .putLong("userId", loginResponse.getUserId())
                                .putString("nickname", loginResponse.getNickname())
                                .putString("avatarUrl", loginResponse.getAvatarUrl())
                                .apply();


                        String savedToken = sp.getString("token", null);
                        Log.d("登录后TOKEN验证", "SharedPreferences 中保存的 token = " + savedToken);



                        // 根据角色跳转到不同界面：用户进入 MainActivity（包含底部导航），跑腿员进入 CourierActivity
                        Intent intent;
                        if ("user".equalsIgnoreCase(loginResponse.getRole())) {
                            intent = new Intent(LoginActivity.this, UserActivity.class);
                        } else if ("courier".equalsIgnoreCase(loginResponse.getRole())) {
                            intent = new Intent(LoginActivity.this, CourierActivity.class);
                        } else {
                            intent = new Intent(LoginActivity.this, UserActivity.class);
                        }
                        intent.putExtra("token", loginResponse.getToken());
                        ApiClient.clearInstance();  // 强制下次重新构造带 token 的 Retrofit

                        startActivity(intent);
                        finish();
                    } else {
                        // 统一提示“用户名或密码错误”
                        Toast.makeText(LoginActivity.this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "登录失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
