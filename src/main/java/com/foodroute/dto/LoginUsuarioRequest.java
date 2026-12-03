
package com.foodroute.dto;

public class LoginUsuarioRequest {

    private String email;
    private String password;

    public LoginUsuarioRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
