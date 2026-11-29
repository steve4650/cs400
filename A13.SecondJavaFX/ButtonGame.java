import javafx.application.Application;
import javafx.scene.layout.BorderPane;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Label;

public class ButtonGame extends Application {

  @Override
  public void start(final Stage stage) {
    BorderPane root = new BorderPane();
    Scene scene = new Scene(root, 600, 500);
    Label label = new Label("Score: 0");
    root.setTop(label);
    stage.setTitle("ButtonGame");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    Application.launch(args);
  }
}
