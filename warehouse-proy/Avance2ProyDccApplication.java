package org.example.avance2_proydcc;

import org.example.avance2_proydcc.io.ui;
import org.example.avance2_proydcc.view.menuPrincipal;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;

@SpringBootApplication
public class Avance2ProyDccApplication {

    public static void main(String[] args) {
        SpringApplication.run(Avance2ProyDccApplication.class, args);

        menuPrincipal menu = new menuPrincipal();
        try {
            menu.iniciar();
        } catch (IOException error) {
            ui.println("Error de entrada/salida en el menu principal: " + error.getMessage());
        }
    }

}
