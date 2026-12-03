import java.util.Random;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class ButtonGame extends Application {

  private int score = 0;
  private Label scoreLabel;
  private Button exit;
  private final Random random = new Random();

  @Override
  public void start(final Stage stage) {
    BorderPane root = new BorderPane();
    Scene scene = new Scene(root, 600, 500);

    scoreLabel = new Label("Score: " + score);
    root.setTop(scoreLabel);

    exit = new Button("Exit");
    exit.setOnAction(event -> Platform.exit());
    root.setBottom(exit);

    Pane pane = new Pane();
    root.setCenter(pane);

    Button[] buttons = new Button[9];
    buttons[0] = new Button("Click me!");
    buttons[0].setOnAction(
        event -> {
          score++;
          scoreLabel.setText("Score: " + score);
          scrambleButtons(random, buttons);
          exit.requestFocus();
        });

    for (int i = 1; i < buttons.length; i++) {
      Button button = new Button("Click me?");
      button.setOnAction(
          event -> {
            score--;
            scoreLabel.setText("Score: " + score);
            scrambleButtons(random, buttons);
            exit.requestFocus();
          });
      buttons[i] = button;
    }
    pane.getChildren().addAll(buttons);

    scrambleButtons(random, buttons);
    exit.requestFocus();

    stage.setTitle("ButtonGame");
    stage.setScene(scene);
    stage.show();
  }

  private void scrambleButtons(Random random, Button[] buttons) {
    for (Button button : buttons) {
      button.setLayoutX(random.nextInt(500));
      button.setLayoutY(random.nextInt(400));
    }
  }

  public static void main(String[] args) {
    Application.launch(args);
  }
}
