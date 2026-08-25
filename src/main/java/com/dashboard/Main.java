package com.dashboard;

/**
 * Clase de arranque separada de la Application.
 * Esto evita problemas al empaquetar con jpackage/shade,
 * ya que JavaFX a veces falla al lanzar directo desde una clase
 * que extiende Application dentro de un fat-jar.
 */
public class Main {
    public static void main(String[] args) {
        App.main(args);
    }
}
