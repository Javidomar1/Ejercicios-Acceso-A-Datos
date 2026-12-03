/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.serializacion;

import java.io.Serializable;

public class Mando implements Serializable {

    private static final long serialVersionUID = 1L;

    private String modelo;
    private boolean inalambrico;

    public Mando(String modelo, boolean inalambrico) {
        this.modelo = modelo;
        this.inalambrico = inalambrico;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public boolean isInalambrico() {
        return inalambrico;
    }

    public void setInalambrico(boolean inalambrico) {
        this.inalambrico = inalambrico;
    }

    @Override
    public String toString() {
        return "Mando: " + modelo + (inalambrico ? " (Inalámbrico)" : " (Con cable)");
    }
}
