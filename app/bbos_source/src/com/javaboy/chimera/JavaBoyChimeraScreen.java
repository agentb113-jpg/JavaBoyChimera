package com.javaboy.chimera;

import net.rim.device.api.ui.container.MainScreen;
import net.rim.device.api.ui.Graphics;
import net.rim.device.api.system.Characters;
import net.rim.device.api.system.Display;

/**
 * Main GUI and execution thread for the JavaBoyChimera BlackBerry Bold GBC emulator.
 * Uses native RIM OS 7.1 drawing APIs to render frames.
 */
public class JavaBoyChimeraScreen extends MainScreen implements Runnable {
    private GbcMmu mmu;
    private GbcPpu ppu;
    private GbcCpu cpu;

    private boolean running = true;
    private Thread emuThread;

    // Game Boy Joypad status byte (0xFF = idle/no keys pressed)
    private int joypadState = 0xFF;

    public JavaBoyChimeraScreen() {
        super(MainScreen.NO_VERTICAL_SCROLL | MainScreen.NO_HORIZONTAL_SCROLL);
        
        setTitle("JavaBoyChimera");

        mmu = new GbcMmu();
        ppu = new GbcPpu(mmu);
        cpu = new GbcCpu(mmu, ppu);

        // Preload a simple infinite-loop ROM stub directly into execution memory
        byte[] bootRom = new byte[32768];
        bootRom[0x100] = (byte)0xC3; // JP Instruction
        bootRom[0x101] = (byte)0x00;
        bootRom[0x102] = (byte)0x01; // Jump back to 0x0100
        mmu.loadRom(bootRom);

        // Spawn high-priority thread to execute emulator clock steps
        emuThread = new Thread(this);
        emuThread.setPriority(Thread.MAX_PRIORITY);
        emuThread.start();
    }

    public void run() {
        while (running) {
            // Emulate 1 visual frame (~70,224 clock cycles)
            int cycles = 0;
            while (cycles < 70224) {
                cycles += cpu.step();
            }

            // Invalidate screen to trigger paint() on UI thread
            invalidate();

            try {
                Thread.sleep(16); // Target ~60 Frames Per Second
            } catch (InterruptedException e) {
                // Thread sleep interrupted
            }
        }
    }

    protected void paint(Graphics graphics) {
        super.paint(graphics);

        int screenWidth = Display.getWidth();
        int screenHeight = Display.getHeight();

        // Calculate dynamic integer pixel scaling
        int scale = Math.min(screenWidth / 160, screenHeight / 144);
        if (scale < 1) scale = 1;

        int drawWidth = 160 * scale;
        int drawHeight = 144 * scale;
        int startX = (screenWidth - drawWidth) / 2;
        int startY = (screenHeight - drawHeight) / 2;

        int[] buffer = ppu.pixels;

        if (scale == 1) {
            graphics.drawARGB(buffer, 0, 160, startX, startY, 160, 144);
        } else {
            // Fast nearest-neighbor scaler loop
            int[] scaledBuffer = new int[drawWidth * drawHeight];
            for (int y = 0; y < drawHeight; y++) {
                int srcY = y / scale;
                for (int x = 0; x < drawWidth; x++) {
                    int srcX = x / scale;
                    scaledBuffer[y * drawWidth + x] = buffer[srcY * 160 + srcX];
                }
            }
            graphics.drawARGB(scaledBuffer, 0, drawWidth, startX, startY, drawWidth, drawHeight);
        }

        // Draw modern status banner on remaining screen space (JavaBoyChimera branding)
        graphics.setColor(0x001B1A1E);
        graphics.fillRect(0, 0, screenWidth, startY);
        graphics.fillRect(0, startY + drawHeight, screenWidth, screenHeight - (startY + drawHeight));
        graphics.setColor(0x008BAC0F); // Lime green accent color from the Chimera skull
        graphics.drawString("JAVABOYCHIMERA: ACTIVE 60FPS", 15, 6);
    }

    protected boolean keyChar(char key, int status, int time) {
        // Map physical Bold QWERTY inputs to the Joypad Register (0xFF00)
        switch (key) {
            case 'z':
            case 'Z':
                joypadState &= ~0x01; // Button A
                break;
            case 'x':
            case 'X':
                joypadState &= ~0x02; // Button B
                break;
            case Characters.SPACE:
                joypadState &= ~0x04; // Select
                break;
            case Characters.ENTER:
                joypadState &= ~0x08; // Start
                break;
            case 'w':
            case 'W':
                joypadState &= ~0x40; // D-Pad Up
                break;
            case 's':
            case 'S':
                joypadState &= ~0x80; // D-Pad Down
                break;
            case 'a':
            case 'A':
                joypadState &= ~0x20; // D-Pad Left
                break;
            case 'd':
            case 'D':
                joypadState &= ~0x10; // D-Pad Right
                break;
        }
        mmu.writeByte(0xFF00, joypadState);
        return true;
    }

    protected boolean keyUp(int keycode, int time) {
        int key = keycode & 0xFFFF;
        // Release physical Bold QWERTY keys
        switch (key) {
            case 'z':
            case 'Z':
                joypadState |= 0x01;
                break;
            case 'x':
            case 'X':
                joypadState |= 0x02;
                break;
            case Characters.SPACE:
                joypadState |= 0x04;
                break;
            case Characters.ENTER:
                joypadState |= 0x08;
                break;
            case 'w':
            case 'W':
                joypadState |= 0x40;
                break;
            case 's':
            case 'S':
                joypadState |= 0x80;
                break;
            case 'a':
            case 'A':
                joypadState |= 0x20;
                break;
            case 'd':
            case 'D':
                joypadState |= 0x10;
                break;
        }
        mmu.writeByte(0xFF00, joypadState);
        return true;
    }

    public void close() {
        running = false;
        super.close();
    }
}
