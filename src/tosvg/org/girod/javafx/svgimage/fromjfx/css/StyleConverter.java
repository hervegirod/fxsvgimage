/*
Copyright (c) 2026, Hervé Girod
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

1. Redistributions of source code must retain the above copyright notice, this
   list of conditions and the following disclaimer.

2. Redistributions in binary form must reproduce the above copyright notice,
   this list of conditions and the following disclaimer in the documentation
   and/or other materials provided with the distribution.

3. Neither the name of the copyright holder nor the names of its
   contributors may be used to endorse or promote products derived from
   this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

Alternatively if you have any questions about this project, you can visit
the project website at the project page on https://github.com/hervegirod/fxsvgimage
 */
package org.girod.javafx.svgimage.fromjfx.css;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.Node;

/**
 * Converts style properties for a Node from JavaFX to SVG.
 *
 * @since 1.9.2
 */
public class StyleConverter {
   private static final Pattern RULE = Pattern.compile("\\-([0-9a-zA-Z_\\-]+)\\s*:\\s*([0-9a-zA-Z_\\-]+)");
   private static StyleConverter styles = null;
   private final Map<String, String> svgToJFX = new HashMap<>();

   private StyleConverter() {
      setup();
   }

   /**
    * Return the unique instance.
    *
    * @return the instance
    */
   public static StyleConverter getInstance() {
      if (styles == null) {
         styles = new StyleConverter();
      }
      return styles;
   }

   /**
    * Convert a JavaFX style property to the associatd SVG style attribute.
    *
    * @param node the JavaFX Node
    * @param parentProperties the paretn properties
    * @param style the JavaFX style property
    * @return the SVG style attribute
    */
   public static StyleResult convertStyle(Node node, Map<String, String> parentProperties, String style) {
      getInstance();
      return styles.convertStyleImpl(node, parentProperties, style);
   }

   private StyleResult convertStyleImpl(Node node, Map<String, String> parentProperties, String style) {
      Map<String, String> properties = new HashMap<>();
      StringBuilder buf = new StringBuilder();
      boolean isEmpty = true;
      StringTokenizer tok = new StringTokenizer(style, ";");
      while (tok.hasMoreTokens()) {
         String rule = tok.nextToken().trim();
         Matcher m = RULE.matcher(rule);
         if (m.matches()) {
            String key = m.group(1);
            if (svgToJFX.containsKey(key)) {
               key = svgToJFX.get(key);
               String value = m.group(2);
               properties.put(key, value);
               buf.append(key).append(": ").append(value).append(";");
               isEmpty = false;
            }
         }
      }
      if (parentProperties != null) {
         Iterator<String> it = parentProperties.keySet().iterator();
         while (it.hasNext()) {
            String key = it.next();
            if (!properties.containsKey(key)) {
               properties.put(key, "inherit");
               buf.append(key).append(": ").append("inherit").append(";");
            }
         }
      }

      if (!isEmpty) {
         return new StyleResult(properties, buf.toString());
      } else {
         return new StyleResult();
      }
   }

   private void addStyle(String jfxKey, String cssKey) {
      svgToJFX.put(jfxKey, cssKey);
   }

   private void setup() {
      addStyle("fx-opacity", "opacity");
      addStyle("fx-background-color", "background-color");
      addStyle("fx-background-radius", "border-radius");
      addStyle("fx-border-radius", "border-radius");
      addStyle("fx-border-color", "border-color");
      addStyle("fx-border-width", "border-width");
      addStyle("fx-border-style", "fx-border-style");
      addStyle("fx-border-style", "fx-border-style");
      addStyle("fx-fill", "fill");
      addStyle("fx-stroke", "stroke");
      addStyle("fx-stroke-width", "stroke-width");
      addStyle("fx-stroke-dash-array", "stroke-dasharray");
      addStyle("fx-stroke-dash-offset", "stroke-dashoffset");
      addStyle("fx-stroke-line-cap", "stroke-linecap");
      addStyle("fx-stroke-line-join", "stroke-linejoin");
      addStyle("fx-stroke-miter-limit", "stroke-miterlimit");
      addStyle("fx-text-fill", "fill");
      addStyle("fx-text-alignment", "text-align");
      addStyle("fx-text-overrun", "text-overflow");
      addStyle("fx-font", "font");
      addStyle("fx-font-family", "font-family");
      addStyle("fx-font-size", "font-size");
      addStyle("fx-font-style", "font-style");
      addStyle("fx-font-weight", "font-weight");
   }

}
