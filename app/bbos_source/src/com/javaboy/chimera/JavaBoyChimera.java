package com.javaboy.chimera;

import net.rim.device.api.ui.UiApplication;

/**
 * Main entry point for the JavaBoyChimera BlackBerry OS 7.1 Application.
 */
public class JavaBoyChimera extends UiApplication {
    
    public static void main(String[] args) {
        JavaBoyChimera app = new JavaBoyChimera();
        app.enterEventDispatcher();
    }
    
    public JavaBoyChimera() {
        pushScreen(new JavaBoyChimeraScreen());
    }
}
