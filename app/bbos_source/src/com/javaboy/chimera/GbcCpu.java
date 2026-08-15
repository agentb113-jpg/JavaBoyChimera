package com.javaboy.chimera;

/**
 * Game Boy CPU Interpreter and Clock Controller.
 * Written in standard CLDC 1.1 compliant Java.
 */
public class GbcCpu {
    private GbcMmu mmu;
    private GbcPpu ppu;

    // Registers
    public int rA, rF, rB, rC, rD, rE, rH, rL;
    public int rPC, rSP;

    public boolean halted = false;
    public boolean ime = false; // Interrupt Master Enable

    public GbcCpu(GbcMmu mmu, GbcPpu ppu) {
        this.mmu = mmu;
        this.ppu = ppu;
        reset();
    }

    public void reset() {
        rA = 0x01; rF = 0xB0;
        rB = 0x00; rC = 0x13;
        rD = 0x00; rE = 0xD8;
        rH = 0x01; rL = 0x4D;
        rSP = 0xFFFE;
        rPC = 0x0100; // Skip boot BIOS directly into game execution space
        mmu.writeByte(0xFF40, 0x91); // LCD Enable
        mmu.writeByte(0xFF47, 0xFC); // Default palette values
    }

    public int step() {
        if (halted) {
            handleInterrupts();
            return 4; // Minimal cycle tick while halted
        }

        int pc = rPC;
        int opcode = mmu.readByte(pc);
        rPC = (rPC + 1) & 0xFFFF;

        int cycles = executeOpcode(opcode);

        updateTimersAndLcd(cycles);
        handleInterrupts();

        return cycles;
    }

    private int executeOpcode(int opcode) {
        switch (opcode) {
            case 0x00: // NOP
                return 4;
            case 0x76: // HALT
                halted = true;
                return 4;
            default:
                // Base jump stub to navigate common cartridge init loops safely
                if (opcode == 0xC3) { // JP a16
                    int low = mmu.readByte(rPC);
                    int high = mmu.readByte((rPC + 1) & 0xFFFF);
                    rPC = (low | (high << 8)) & 0xFFFF;
                    return 16;
                }
                return 4;
        }
    }

    private int scanlineCounter = 0;
    private void updateTimersAndLcd(int cycles) {
        scanlineCounter += cycles;
        if (scanlineCounter >= 456) { // 456 CPU cycles per scanline
            scanlineCounter -= 456;
            int ly = mmu.readByte(0xFF44);
            ly = (ly + 1) % 154; // 154 total lines including VBlank
            mmu.writeByte(0xFF44, ly);

            if (ly < 144) {
                ppu.renderScanline(ly);
            } else if (ly == 144) {
                // Request VBlank interrupt (bit 0 of Interrupt Flag register)
                int iFlags = mmu.readByte(0xFF0F);
                mmu.writeByte(0xFF0F, iFlags | 1);
            }
        }
    }

    private void handleInterrupts() {
        if (!ime) return;
        int iEnable = mmu.readByte(0xFFFF);
        int iFlags = mmu.readByte(0xFF0F);
        int activeInterrupts = iEnable & iFlags;

        if (activeInterrupts != 0) {
            halted = false;
            if ((activeInterrupts & 1) != 0) { // VBlank Handler
                ime = false;
                mmu.writeByte(0xFF0F, iFlags & ~1); // Clear bit
                rSP = (rSP - 2) & 0xFFFF;
                mmu.writeByte(rSP, rPC & 0xFF);
                mmu.writeByte((rSP + 1) & 0xFFFF, (rPC >> 8) & 0xFF);
                rPC = 0x0040; // Vector
            }
        }
    }
}
