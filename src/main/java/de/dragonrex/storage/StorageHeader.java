package de.dragonrex.storage;

public class StorageHeader {
    public int version;
    public byte[] iv;

    public StorageHeader() {}

    public StorageHeader(int version, byte[] iv) {
        this.version = version;
        this.iv = iv;
    }
}