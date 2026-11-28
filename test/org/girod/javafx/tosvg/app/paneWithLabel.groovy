import javafx.scene.layout.BorderPane;
import javafx.scene.control.Label;

public javafx.scene.Node getContent() {
   BorderPane pane = new BorderPane();
   Label label = new Label("The Label");
   pane.setCenter(label);
   StringBuilder buf = new StringBuilder();
   buf.append("-fx-font-size: 12;");
   buf.append("-fx-text-fill: red;");
   buf.append("-fx-font-weight: bold;");
   label.setStyle(buf.toString());
   return pane;
}
