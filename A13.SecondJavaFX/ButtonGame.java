import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ButtonGame extends Application {

  @Override
  public void start(final Stage stage) {
    Group root = new Group();
    Scene scene = new Scene(root, 600, 500);
    stage.setTitle("ButtonGame");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    Application.launch(args);
  }
}
