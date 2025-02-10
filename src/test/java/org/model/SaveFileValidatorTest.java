package org.model;

import com.google.gson.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.model.matchConfig.Match;
import org.saveload.SaveFileValidator;
import org.model.matchConfig.Setup;
import org.saveload.SlotSave;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class SaveFileValidatorTest {

    SaveFileValidator saveFileValidator;
    File file;

    @BeforeEach
    void SetUp()
    {
        this.saveFileValidator = new SaveFileValidator();
        this.file = new File("./test.json");
    }

    @AfterEach
    void TearDown()
    {
        this.saveFileValidator = null;
        file = null;
    }

    @Test
    @DisplayName("Loading empty file should not work")
    void loadingEmptyFileShouldNotWork()
    {
        try(FileWriter writer = new FileWriter(file)) {
            writer.write("");
            assertFalse(saveFileValidator.validate(file));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Test
    @DisplayName("Loading a file without context should not work")
    void loadingFileWithoutContextShouldNotWork()
    {
        try(FileWriter writer = new FileWriter(file)) {
            writer.write("{}");
            assertFalse(saveFileValidator.validate(file));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("loading different file format should not work")
    void loadingFileWithTXTFormatShouldNotWork()
    {
        File file = new File("./test.txt");
        assertFalse(saveFileValidator.validate(file));
    }

    @Test
    @DisplayName("Loading match file with incomplete data should not work")
    void loadingFileWithIncompleteDataSouldNotWork()
    {
        Match match = new Setup().build().getMatch();
        SlotSave slotSave = new SlotSave();
        String json = slotSave.serialize(match);
        JsonElement element = JsonParser.parseString(json);
        JsonObject jsonObj = element.getAsJsonObject();
        jsonObj.remove("board");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonWithoutBoard = gson.toJson(jsonObj);
        try(FileWriter writer = new FileWriter(file)) {
            writer.write(jsonWithoutBoard);
            assertFalse(saveFileValidator.validate(file));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}
