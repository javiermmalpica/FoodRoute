package com.foodroute.dto;

import com.foodroute.model.RolUsuario;

public class RegistroUsuarioRequest {

    private String nombre;
    private String email;
    private String password;
    private RolUsuario rol = RolUsuario.USUARIO;

    public RegistroUsuarioRequest() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}