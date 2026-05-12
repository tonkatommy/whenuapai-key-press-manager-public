package wkpm;

import javafx.application.Application;
import javafx.stage.Stage;
import wkpm.ui.MainWindow;
import wkpm.util.AppConfig;
import wkpm.util.InactivityManager;

public class App extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        AppConfig config = new AppConfig();
        MainWindow mainWindow = new MainWindow(primaryStage, config);
        mainWindow.show();

        InactivityManager inactivity = new InactivityManager(config.getInactivityTimeoutMinutes());
        inactivity.attach(primaryStage.getScene());
        inactivity.setOnTimeout(mainWindow::resetToFirstTab);
    }
}
