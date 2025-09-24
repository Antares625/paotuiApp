package com.cy.quickrunnerapp.login;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.RegistrationRequest;
import com.cy.quickrunnerapp.model.RegistrationResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrationActivity extends AppCompatActivity {

    private EditText etRegUsername, etRegPassword, etRegEmail, etRegPhone;
    private RadioGroup rgRegRole;
    private RadioButton rbRegUser, rbRegCourier;
    private Button btnRegRegister;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        etRegUsername = findViewById(R.id.etRegUsername);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPhone = findViewById(R.id.etRegPhone);
        rgRegRole = findViewById(R.id.rgRegRole);
        rbRegUser = findViewById(R.id.rbRegUser);
        rbRegCourier = findViewById(R.id.rbRegCourier);
        btnRegRegister = findViewById(R.id.btnRegRegister);

        apiService = ApiClient.getRetrofit(this).create(ApiService.class);

        btnRegRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                register();
            }
        });
    }

    private void register() {
        String username = etRegUsername.getText().toString().trim();
        String password = etRegPassword.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String phone = etRegPhone.getText().toString().trim();

        // 根据角色选择
        String role = "user";
        int selectedId = rgRegRole.getCheckedRadioButtonId();
        if (selectedId == rbRegCourier.getId()) {
            role = "courier";
        }

        if(username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()){
            Toast.makeText(this, "请填写所有字段", Toast.LENGTH_SHORT).show();
            return;
        }

        RegistrationRequest request = new RegistrationRequest();
        request.setUsername(username);
        request.setPassword(password);
        request.setEmail(email);
        request.setPhone(phone);
        request.setRole(role);

        Call<RegistrationResponse> call = apiService.register(request);
        call.enqueue(new Callback<RegistrationResponse>() {
            @Override
            public void onResponse(Call<RegistrationResponse> call, Response<RegistrationResponse> response) {
                if(response.isSuccessful() && response.body() != null) {
                    RegistrationResponse regResponse = response.body();
                    if("Registration successful".equals(regResponse.getMessage())){
                        Toast.makeText(RegistrationActivity.this, "注册成功", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegistrationActivity.this, regResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(RegistrationActivity.this, "注册失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistrationResponse> call, Throwable t) {
                Toast.makeText(RegistrationActivity.this, "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
