package com.javaboy.chimera;

/**
 * Picture Processing Unit (PPU) for rendering Game Boy tiles and maps.
 * Written in standard CLDC 1.1 compliant Java.
 */
public class GbcPpu {
    private GbcMmu mmu;
    public int[] pixels = new int[160 * 144];

    // Standard original GB monochrome palette (greenish shades)
    private static final int[] PALETTE = {
        0xFFE0F8D0, // Lightest Green
        0xFF88C070, // Light Green
        0xFF346856, // Dark Green
        0xFF081820  // Darkest Green
    };

    public GbcPpu(GbcMmu mmu) {
        this.mmu = mmu;
    }

    public void renderScanline(int ly) {
        if (ly < 0 || ly >= 144) return;

        // LCDC Register (0xFF40)
        int lcdc = mmu.readByte(0xFF40);
        if ((lcdc & 0x80) == 0) {
            // LCD is disabled, fill with white background
            for (int x = 0; x < 160; x++) {
                pixels[ly * 160 + x] = 0xFFE0F8D0;
            }
            return;
        }

        int scy = mmu.readByte(0xFF42);
        int scx = mmu.readByte(0xFF43);

        // Determine Tile Map and Tile Data offsets
        int tileMapAddr = ((lcdc & 0x08) != 0) ? 0x9C00 : 0x9800;
        int tileDataAddr = ((lcdc & 0x10) != 0) ? 0x8000 : 0x8800;
        boolean signedTileIndices = ((lcdc & 0x10) == 0);

        int yPos = (ly + scy) & 0xFF;
        int tileRow = yPos / 8;
        int tileY = yPos % 8;

        for (int px = 0; px < 160; px++) {
            int xPos = (px + scx) & 0xFF;
            int tileCol = xPos / 8;
            int tileX = xPos % 8;

            // Read tile map index
            int tileMapIndexAddr = tileMapAddr + (tileRow * 32) + tileCol;
            int tileIndex = mmu.readByte(tileMapIndexAddr);

            // Read tile pixel data
            int tileDataOffset;
            if (signedTileIndices) {
                byte signedIndex = (byte) tileIndex;
                tileDataOffset = tileDataAddr + ((signedIndex + 128) * 16);
            } else {
                tileDataOffset = tileDataAddr + (tileIndex * 16);
            }

            // Fetch high and low bytes for the current 2bpp pixel line of the tile
            int byte1 = mmu.readByte(tileDataOffset + (tileY * 2));
            int byte2 = mmu.readByte(tileDataOffset + (tileY * 2) + 1);

            int bit = 7 - tileX;
            int colorBit0 = (byte1 >> bit) & 1;
            int colorBit1 = (byte2 >> bit) & 1;
            int colorId = (colorBit1 << 1) | colorBit0;

            // Map to the active Background Palette (BGP register at 0xFF47)
            int bgp = mmu.readByte(0xFF47);
            int paletteIndex = (bgp >> (colorId * 2)) & 3;

            pixels[ly * 160 + px] = PALETTE[paletteIndex];
        }
    }
}
