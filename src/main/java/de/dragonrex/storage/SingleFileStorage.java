package de.dragonrex.storage;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import de.dragonrex.util.Crypto;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.SecretKey;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class SingleFileStorage<T> {

    private final File file;
    private final File tempFile;
    private final Class<T> type;
    private final int version;
    private final SecretKey key;

    private final ThreadLocal<Kryo> kryo = ThreadLocal.withInitial(() -> {
        Kryo k = new Kryo();
        k.setRegistrationRequired(false);
        return k;
    });

    public SingleFileStorage(
            File file,
            Class<T> type,
            int version,
            String password
    ) {
        this.file = file;
        this.tempFile = new File(file.getAbsolutePath() + ".tmp");
        this.type = type;
        this.version = version;
        this.key = Crypto.keyFromPassword(password);
    }

    // ======================
    // SAVE (ATOMIC)
    // ======================
    public synchronized void save(T object) {
        file.getParentFile().mkdirs();

        byte[] iv = Crypto.randomIV();

        try (
                FileOutputStream fos = new FileOutputStream(tempFile);
                DataOutputStream dos = new DataOutputStream(fos)
        ) {
            // IV unverschlüsselt schreiben
            dos.writeInt(iv.length);
            dos.write(iv);

            Cipher cipher = Crypto.encrypt(key, iv);

            try (
                    CipherOutputStream cos = new CipherOutputStream(dos, cipher);
                    GZIPOutputStream gzip = new GZIPOutputStream(cos);
                    Output output = new Output(gzip)
            ) {
                Kryo k = kryo.get();
                k.writeObject(output, new StorageHeader(version, iv));
                k.writeObject(output, object);
                output.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            // ATOMIC MOVE
            Files.move(
                    tempFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ======================
    // LOAD
    // ======================
    public synchronized T load() {
        if (!file.exists()) return null;

        try (
                FileInputStream fis = new FileInputStream(file);
                DataInputStream dis = new DataInputStream(fis)
        ) {
            int ivLen = dis.readInt();
            byte[] iv = dis.readNBytes(ivLen);

            Cipher cipher = Crypto.decrypt(key, iv);

            try (
                    CipherInputStream cis = new CipherInputStream(dis, cipher);
                    GZIPInputStream gzip = new GZIPInputStream(cis);
                    Input input = new Input(gzip)
            ) {
                Kryo k = kryo.get();

                StorageHeader header = k.readObject(input, StorageHeader.class);
                if (header.version != version) {
                    throw new IllegalStateException(
                            "Version mismatch: " +
                                    header.version + " != " + version
                    );
                }

                return k.readObject(input, type);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

