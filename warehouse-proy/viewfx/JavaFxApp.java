package org.example.avance2_proydcc.viewfx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.example.avance2_proydcc.Avance2ProyDccApplication;
import org.example.avance2_proydcc.viewfx.navigation.SceneManager;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFxApp extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        springContext = new SpringApplicationBuilder(Avance2ProyDccApplication.class)
                .headless(false)
                .run(getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void start(Stage stage) throws Exception {
        SceneManager.init(stage, springContext);
        SceneManager.showMainMenu();
    }

    @Override
    public void stop() {
        springContext.close();
        Platform.exit();
    }
}
