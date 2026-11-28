import javafx.scene.layout.Pane;

public javafx.scene.Node getContent() {
   Pane pane = new Pane();
   StringBuilder buf = new StringBuilder();
   buf.append("-fx-background-color: ").append("#FFCC00").append(";");
   buf.append("-fx-border-color: ").append("black").append(";");
   buf.append("-fx-border-width: ").append(1).append(";");
   pane.setStyle(buf.toString());
   return pane;
}
