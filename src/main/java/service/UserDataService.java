package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j;
import model.UserData;

import java.io.File;
import java.io.IOException;

@Log4j
public class UserDataService {
    private static final String DATA_PATH = "userdata/";
    private final ObjectMapper mapper = new ObjectMapper();

    public UserData load(long chatId) {
        File file = new File(DATA_PATH + chatId + ".json");
        if (!file.exists()) {
            return new UserData();
        }
        try {
            return mapper.readValue(file, UserData.class);
        } catch (IOException e) {
            log.error("Error " + e);
            return new UserData();
        }
    }

    public void save(UserData data) {
        File dir = new File(DATA_PATH);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            mapper.writeValue(new File(DATA_PATH + data.chatId + ".json"), data);
        } catch (IOException e) {
            log.error("Error " + e);
        }
    }
}