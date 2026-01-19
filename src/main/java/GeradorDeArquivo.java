import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;

public class GeradorDeArquivo {
    public void salvaJson(Cambio cambio) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String nomeArquivo = "cambio_" + cambio.base_code() + "_" + cambio.target_code() + ".json";
        FileWriter escrita = new FileWriter(nomeArquivo);
        escrita.write(gson.toJson(cambio));
        escrita.close();
    }
}
