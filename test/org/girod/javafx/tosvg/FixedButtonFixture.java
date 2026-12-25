package org.girod.javafx.tosvg;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import static org.junit.Assert.*;

/** Fixed input geometry and paints; expected SVG values remain literal fixture data. */
class FixedButtonFixture extends AbstractSVGConverterUtils {
   private final boolean disabled;

   FixedButtonFixture(boolean disabled) {
      this.disabled = disabled;
   }

   @Override
   protected Node getContent() {
      Button button = new Button("Hello World!");
      button.setFont(Font.font("System", 12));
      button.setTextFill(Color.BLACK);
      button.setMinSize(120, 40);
      button.setPrefSize(120, 40);
      button.setMaxSize(120, 40);
      LinearGradient first = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
         new Stop(0, Color.rgb(253, 253, 253)), new Stop(1, Color.rgb(225, 225, 225)));
      LinearGradient second = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
         new Stop(0, Color.rgb(239, 239, 239)), new Stop(1, Color.rgb(217, 217, 217)));
      button.setBackground(new Background(
         new BackgroundFill(new Color(1, 1, 1, 0.73), new CornerRadii(1), Insets.EMPTY),
         new BackgroundFill(Color.rgb(181, 181, 181), new CornerRadii(1), new Insets(1)),
         new BackgroundFill(first, new CornerRadii(1), new Insets(2)),
         new BackgroundFill(second, CornerRadii.EMPTY, new Insets(3))));
      button.setDisable(disabled);
      return button;
   }

   @Override
   protected void prepareForExport(Node content) {
      Text text = (Text) content.lookup(".text");
      assertNotNull("Button text must have been laid out", text);
      // Isolate converter tests from the platform font's baseline and preferred width.
      text.setLayoutX(8);
      text.setLayoutY(17);
   }
}
