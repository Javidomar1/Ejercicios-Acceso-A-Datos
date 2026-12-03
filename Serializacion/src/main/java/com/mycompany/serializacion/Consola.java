package com.mycompany.serializacion;

import java.io.Serializable;
import java.util.ArrayList;

public class Consola implements Serializable {

    private static final long serialVersionUID = 1L;
    public static int totalConsolas = 0;
    private transient String claveParental;
    private String nombre;
    private int capacidadGB;
    private Mando mando;
    private ArrayList<Juego> juegos;

    public Consola(String claveParental, String nombre, int capacidadGB, Mando mando, ArrayList<Juego> juegos) {
        this.claveParental = claveParental;
        this.nombre = nombre;
        this.capacidadGB = capacidadGB;
        this.mando = mando;
        this.juegos = juegos;
        totalConsolas++;
    }

    public static int getTotalConsolas() {
        return totalConsolas;
    }

    public static void setTotalConsolas(int totalConsolas) {
        Consola.totalConsolas = totalConsolas;
    }

    public String getClaveParental() {
        return claveParental;
    }

    public void setClaveParental(String claveParental) {
        this.claveParental = claveParental;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCapacidadGB() {
        return capacidadGB;
    }

    public void setCapacidadGB(int capacidadGB) {
        this.capacidadGB = capacidadGB;
    }

    public Mando getMando() {
        return mando;
    }

    public void setMando(Mando mando) {
        this.mando = mando;
    }

    public ArrayList<Juego> getJuegos() {
        return juegos;
    }

    public void setJuegos(ArrayList<Juego> juegos) {
        this.juegos = juegos;
    }

    @Override
    public String toString() {
        return "Consola: " + nombre + " (" + capacidadGB + "GB) | Clave(transient): " + claveParental
                + " | Total(static): " + totalConsolas + " | " + mando + " | Juegos: " + juegos;
    }
}