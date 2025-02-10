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
    void SetUp() throws IOException {
        this.saveFileValidator = new SaveFileValidator();
        this.file = File.createTempFile("test", ".json");
    }

    @AfterEach
    void TearDown()
    {
        this.saveFileValidator = null;
        SlotSave slotSave = new SlotSave();
        slotSave.delete(SlotSave.SAVE_SLOT_DEV);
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
    @DisplayName("False file format should not be valid")
    void falseFileFormatShouldNotBeValid()
    {
        try
        {
            File txt = File.createTempFile("test", "txt");
            assertFalse(saveFileValidator.validate(txt));

        } catch (IOException e)
        {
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

}
