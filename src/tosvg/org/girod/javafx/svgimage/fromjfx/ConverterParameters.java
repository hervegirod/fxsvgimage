/*
Copyright (c) 2022, 2025, 2026 Hervé Girod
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
package org.girod.javafx.svgimage.fromjfx;

import javafx.scene.paint.Color;

/**
 * The parameters used for saving a node hierarchy.
 *
 * @version 1.9.2
 */
public class ConverterParameters {
   /**
    * The forced width of the svg output. It is -1 by default (width is not forced).
    */
   public double width = -1;
   /**
    * The minimum width of the svg output. It is -1 by default (no minimum width).
    */
   public double minWidth = -1;      
   /**
    * The title. <code>null</code> by default (no title).
    */
   public String title = null;   
   /**
    * The forced height of the svg output. It is -1 by default (height is not forced).
    */
   public double height = -1; 
   /**
    * The minimum height of the svg output. It is -1 by default (no minimum height).
    */
   public double minHeight = -1;    
   /**
    * The insets of the svg content. It will be used to increase the width and height of the resulting svg. By default it is -1 which means that the
    * width and height of the resulting svg will be the width and height of the content. -1 by default (no insets).
    */
   public double insets = -1;    
   /** 
    * Checked to add a viewBox. <code>false</code> by default (no viewbox).
    */
   public boolean hasViewbox = false;   
   /** 
    * Checked if transformation is allowed for the root.
    */
   public boolean allowTransformForRoot = true;      
   /** 
    * The background Color. <code>null</code> by default (no background color).
    */
   public Color background = null;
   /**
    * True if the Disabled state for Nodes is supported. If supported, the color of the Nodes will be gray-scaled. <code>true</code> by default).
    */   
   public boolean isSupportingDisabled = true;
   /**
    * The gray-scale parcent for the disabled Nodes if the Disabled state for Nodes is supported. It is 40 by default.
    */   
   public int grayScalePercent = 40;   

   /**
    * Create parameters with default values.
    */
   public ConverterParameters() {
   }
}
