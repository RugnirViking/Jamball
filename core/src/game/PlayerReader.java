package game;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class PlayerReader {
    public List<Player> content;
    public PlayerReader(String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(path);
        content = mapper.readValue(file, new TypeReference<List<Player>>(){});
    }
}
