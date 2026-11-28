import javafx.scene.shape.Line;
import javafx.scene.paint.Color;


public javafx.scene.Node getContent() {
   Line line = new Line(0, 0, 100, 0);
   
   line.setStroke(Color.RED);
   line.setStrokeWidth(2d);
   line.setStyle("-fx-stroke-dash-array: 4;");
   
   return line;
}
