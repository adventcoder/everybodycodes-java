package common;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.concurrent.Callable;
import java.util.function.Function;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import lombok.RequiredArgsConstructor;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
@RequiredArgsConstructor
public class PartCommand implements Callable<Integer> {
    private final int event;
    private final int quest;
    private final int part;
    private final Function<String, ? extends Solver> solverFactory;
    private final Solver.PartFunction partFunction;

    @Option(names = "--session", defaultValue = "${env:EC_SESSION}")
    private String session;

    @Option(names = "--notes-dir", defaultValue = "notes")
    private Path notesDir;

    @Override
    public Integer call() throws Exception {
        String note = getNote();

        Solver solver = solverFactory.apply(note);

        solver.parse();
        Object result = partFunction.apply(solver);

        System.out.println(result);

        return 0;
    }

    private Path getNoteFile() {
        return notesDir.resolve(String.format("everybody_codess_e%d_q%02d_p%d.txt", event, quest, part));
    }

    private String getNote() throws IOException {
        Path noteFile = getNoteFile();
        if (Files.exists(noteFile)) {
            return Files.readString(noteFile);
        }
        String note = fetchNote();
        try {
            Files.writeString(noteFile, note);
        } catch (IOException ex) {
            Files.deleteIfExists(noteFile);
            throw ex;
        }
        return note;
    }

    private String fetchNote() throws IOException {
        Client client = new Client();
        if (session != null)
            client.setSession(session);

        JsonObject user = client.api("user/me").getAsJsonObject();
        JsonElement seed = user.get("seed");
        if (seed == null)
            throw new IOException("No user logged in with this session");

        JsonObject input = client.getInput(event, quest, seed.getAsString());
        JsonElement encryptedNote = input.get(Integer.toString(part));
        if (encryptedNote == null)
            throw new FileNotFoundException();

        JsonObject questData = client.api(String.format("event/%d/quest/%d", event, quest)).getAsJsonObject();
        JsonElement key = questData.get("key" + part);
        if (key == null)
            throw new IOException("Part " + part + " locked for user");

        try {
            return decrypt(encryptedNote.getAsString(), key.getAsString());
        } catch (GeneralSecurityException ex) {
            throw new IOException(ex);
        }
    }

    private static final String decrypt(String encryptedText, String key) throws GeneralSecurityException {
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(key.substring(0, 16).getBytes(StandardCharsets.UTF_8));

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

        byte[] encryptedBytes = HexFormat.of().parseHex(encryptedText);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}
