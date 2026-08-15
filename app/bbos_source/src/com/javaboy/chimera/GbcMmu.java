package com.javaboy.chimera;

/**
 * Memory Management Unit (MMU) for the JavaBoyChimera GBC Core.
 * Written in standard CLDC 1.1 compliant Java.
 */
public class GbcMmu {
    public byte[] rom;
    public byte[] vram = new byte[8192];
    public byte[] wram = new byte[8192];
    public byte[] oam = new byte[160];
    public byte[] io = new byte[128];
    public byte[] hram = new byte[127];
    public int ie = 0;

    public GbcMmu() {
        rom = new byte[32768]; // Minimum 32KB bank for simple GB ROM
    }

    public void loadRom(byte[] romData) {
        this.rom = romData;
    }

    public int readByte(int addr) {
        if (addr >= 0x0000 && addr < 0x8000) {
            if (addr < rom.length) {
                return rom[addr] & 0xFF;
            }
            return 0;
        } else if (addr >= 0x8000 && addr < 0xA000) {
            return vram[addr - 0x8000] & 0xFF;
        } else if (addr >= 0xC000 && addr < 0xE000) {
            return wram[addr - 0xC000] & 0xFF;
        } else if (addr >= 0xFE00 && addr < 0xFEA0) {
            return oam[addr - 0xFE00] & 0xFF;
        } else if (addr >= 0xFF00 && addr < 0xFF80) {
            return io[addr - 0xFF00] & 0xFF;
        } else if (addr >= 0xFF80 && addr < 0xFFFF) {
            return hram[addr - 0xFF80] & 0xFF;
        } else if (addr == 0xFFFF) {
            return ie;
        }
        return 0;
    }

    public void writeByte(int addr, int val) {
        val &= 0xFF;
        if (addr >= 0x8000 && addr < 0xA000) {
            vram[addr - 0x8000] = (byte) val;
        } else if (addr >= 0xC000 && addr < 0xE000) {
            wram[addr - 0xC000] = (byte) val;
        } else if (addr >= 0xFE00 && addr < 0xFEA0) {
            oam[addr - 0xFE00] = (byte) val;
        } else if (addr >= 0xFF00 && addr < 0xFF80) {
            io[addr - 0xFF00] = (byte) val;
        } else if (addr >= 0xFF80 && addr < 0xFFFF) {
            hram[addr - 0xFF80] = (byte) val;
        } else if (addr == 0xFFFF) {
            ie = val;
        }
    }
}
