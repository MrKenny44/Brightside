package org.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.saveload.SaveFileValidator;

import java.io.File;

public class SaveFileValidatorTest {

    SaveFileValidator saveFileValidator;
    File file;

    @BeforeEach
    void SetUp() {
        this.saveFileValidator = new SaveFileValidator();
        this.file = new File("./test.json");
    }

    @AfterEach
    void TearDown() {
        this.saveFileValidator = null;
        file = null;
    }

    @Test
    @DisplayName("Loading a file without context should not work")
    void loadingEmptyFileShouldNotWork()
    {

    }


}
